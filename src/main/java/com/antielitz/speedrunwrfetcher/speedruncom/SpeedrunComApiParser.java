package com.antielitz.speedrunwrfetcher.speedruncom;

import com.antielitz.speedrunwrfetcher.config.WorldRecordRefreshConfig;
import com.antielitz.speedrunwrfetcher.domain.CategoryVariable;
import com.antielitz.speedrunwrfetcher.domain.CategoryVariableValue;
import com.antielitz.speedrunwrfetcher.domain.Game;
import com.antielitz.speedrunwrfetcher.domain.GameCategory;
import com.antielitz.speedrunwrfetcher.domain.WorldRecord;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SpeedrunComApiParser {

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final WorldRecordRefreshConfig refreshConfig;

  public SpeedrunComApiParser(WorldRecordRefreshConfig refreshConfig) {
    this.refreshConfig = refreshConfig;
  }

  public List<GameCategory> parseGameCategories(String json) {
    try {
      JsonNode data = readDataNode(json);
      Set<String> ignoredCategoryIds = refreshConfig.getIgnoredCategoryIds();

      if (!data.isArray()) {
        throw new RuntimeException("Expected category list from Speedrun API.");
      }

      List<GameCategory> categories = new ArrayList<>();

      for (JsonNode entry : data) {
        String id = entry.path("id").asText();
        String name = entry.path("name").asText();

        if (ignoredCategoryIds.contains(id)) {
          continue;
        }

        categories.add(new GameCategory(id, name));
      }

      return categories;
    } catch (Exception e) {
      throw new RuntimeException("Failed to parse categories", e);
    }
  }

  public List<CategoryVariable> parseRelevantCategoryVariables(String json, String categoryId) {
    try {
      JsonNode data = readDataNode(json);

      if (!data.isArray()) {
        throw new RuntimeException("Expected category variable list from Speedrun API.");
      }

      List<CategoryVariable> variables = new ArrayList<>();

      for (JsonNode entry : data) {
        if (!isRelevantSubcategoryVariable(entry, categoryId)) {
          continue;
        }
        CategoryVariable variable = parseCategoryVariable(entry);
        if (variable.values().isEmpty()) {
          continue;
        }
        variables.add(variable);
      }

      return variables;
    } catch (Exception e) {
      throw new RuntimeException("Failed to parse category variables", e);
    }
  }

  public WorldRecord parseWorldRecord(
      String json, Game game, GameCategory category, List<CategoryVariableValue> variables) {
    try {
      JsonNode data = readDataNode(json);
      JsonNode runs = data.path("runs");

      if (!runs.isArray()) {
        throw new RuntimeException("Expected runs array from Speedrun API leaderboard.");
      }

      if (runs.isEmpty()) {
        return null;
      }

      JsonNode run = runs.get(0).path("run");
      String rawTime = run.path("times").path("primary").asText();
      String time = formatTime(rawTime);

      List<String> players = parsePlayers(data);

      return new WorldRecord(game, category, variables, players, time);
    } catch (Exception e) {
      throw new RuntimeException("Failed to parse WR leaderboard", e);
    }
  }

  private JsonNode readDataNode(String json) throws Exception {
    return objectMapper.readTree(json).path("data");
  }

  private boolean isRelevantSubcategoryVariable(JsonNode entry, String categoryId) {
    boolean isSubcategory = entry.path("is-subcategory").asBoolean(false);
    if (!isSubcategory) {
      return false;
    }

    String variableCategoryId = entry.path("category").asText();
    return categoryId.equals(variableCategoryId);
  }

  private CategoryVariable parseCategoryVariable(JsonNode entry) {
    String variableId = entry.path("id").asText();
    String variableName = entry.path("name").asText();

    List<CategoryVariableValue> values = new ArrayList<>();
    JsonNode valuesNode = entry.path("values").path("values");
    if (valuesNode.isObject()) {
      for (Map.Entry<String, JsonNode> valueEntry : valuesNode.properties()) {
        String valueId = valueEntry.getKey();
        String label = valueEntry.getValue().path("label").asText();
        values.add(new CategoryVariableValue(valueId, label));
      }
    }

    return new CategoryVariable(variableId, variableName, values);
  }

  private List<String> parsePlayers(JsonNode data) {
    List<String> players = new ArrayList<>();
    JsonNode playersNode = data.path("players").path("data");

    if (!playersNode.isArray()) {
      return players;
    }

    for (JsonNode player : playersNode) {
      players.add(player.path("names").path("international").asText());
    }

    return players;
  }

  private String formatTime(String isoDuration) {
    Duration duration = Duration.parse(isoDuration);

    long hours = duration.toHours();
    long minutes = duration.toMinutesPart();
    long seconds = duration.toSecondsPart();

    if (hours > 0) {
      return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }

    return String.format("%d:%02d", minutes, seconds);
  }
}
