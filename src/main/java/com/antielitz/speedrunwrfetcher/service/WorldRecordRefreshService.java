package com.antielitz.speedrunwrfetcher.service;

import com.antielitz.speedrunwrfetcher.config.WorldRecordRefreshConfig;
import com.antielitz.speedrunwrfetcher.domain.CategoryVariable;
import com.antielitz.speedrunwrfetcher.domain.CategoryVariableValue;
import com.antielitz.speedrunwrfetcher.domain.Game;
import com.antielitz.speedrunwrfetcher.domain.GameCategory;
import com.antielitz.speedrunwrfetcher.domain.WorldRecord;
import com.antielitz.speedrunwrfetcher.speedruncom.SpeedrunComApiClient;
import com.antielitz.speedrunwrfetcher.speedruncom.SpeedrunComApiParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WorldRecordRefreshService {

  private static final Logger log = LoggerFactory.getLogger(WorldRecordRefreshService.class);
  private final SpeedrunComApiClient apiClient;
  private final SpeedrunComApiParser parser;
  private final WorldRecordRefreshConfig refreshConfig;

  public WorldRecordRefreshService(
      SpeedrunComApiClient apiClient,
      SpeedrunComApiParser parser,
      WorldRecordRefreshConfig refreshConfig) {
    this.apiClient = apiClient;
    this.parser = parser;
    this.refreshConfig = refreshConfig;
  }

  public List<WorldRecord> fetchAllRecords() {
    long startTime = System.currentTimeMillis();
    List<WorldRecord> worldRecords = new ArrayList<>();
    List<Game> games = refreshConfig.getGames();

    log.info("Starting WR refresh for {} games", games.size());

    for (Game game : games) {
      worldRecords.addAll(fetchWorldRecordsForGame(game));
    }

    long durationMs = System.currentTimeMillis() - startTime;
    log.info("Finished WR refresh with {} records in {} ms", worldRecords.size(), durationMs);

    return worldRecords;
  }

  private List<WorldRecord> fetchWorldRecordsForGame(Game game) {
    String categoriesJson = apiClient.getCategoriesJson(game.id());
    List<GameCategory> categories = parser.parseGameCategories(categoriesJson);
    List<WorldRecord> worldRecords = new ArrayList<>();

    log.info("Game '{}' has {} categories", game.name(), categories.size());

    for (GameCategory category : categories) {
      worldRecords.addAll(fetchWorldRecordsForCategory(game, category));
    }

    return worldRecords;
  }

  private List<WorldRecord> fetchWorldRecordsForCategory(Game game, GameCategory category) {
    String variablesJson = apiClient.getCategoryVariablesJson(category.id());
    List<CategoryVariable> variables =
        parser.parseRelevantCategoryVariables(variablesJson, category.id());
    List<Map<CategoryVariable, CategoryVariableValue>> combinations =
        buildVariableCombinations(variables);
    List<WorldRecord> worldRecords = new ArrayList<>();

    log.info(
        "Category '{}' in game '{}' has {} relevant variables and {} combinations",
        category.name(),
        game.name(),
        variables.size(),
        combinations.size());

    for (Map<CategoryVariable, CategoryVariableValue> combination : combinations) {
      Map<String, String> variableFilters = new LinkedHashMap<>();

      for (Map.Entry<CategoryVariable, CategoryVariableValue> entry : combination.entrySet()) {
        variableFilters.put(entry.getKey().id(), entry.getValue().id());
      }

      String worldRecordJson =
          apiClient.getWorldRecordJson(game.id(), category.id(), variableFilters);
      List<CategoryVariableValue> selectedValues = new ArrayList<>(combination.values());
      WorldRecord worldRecord =
          parser.parseWorldRecord(worldRecordJson, game, category, selectedValues);

      if (worldRecord != null) {
        worldRecords.add(worldRecord);
      }
    }

    return worldRecords;
  }

  private List<Map<CategoryVariable, CategoryVariableValue>> buildVariableCombinations(
      List<CategoryVariable> variables) {
    List<Map<CategoryVariable, CategoryVariableValue>> combinations = new ArrayList<>();
    combinations.add(new LinkedHashMap<>());

    for (CategoryVariable variable : variables) {
      if (variable.values().isEmpty()) {
        continue;
      }

      List<Map<CategoryVariable, CategoryVariableValue>> next = new ArrayList<>();

      for (Map<CategoryVariable, CategoryVariableValue> existing : combinations) {
        for (CategoryVariableValue value : variable.values()) {
          Map<CategoryVariable, CategoryVariableValue> newCombination =
              new LinkedHashMap<>(existing);
          newCombination.put(variable, value);
          next.add(newCombination);
        }
      }

      combinations = next;
    }

    return combinations;
  }
}
