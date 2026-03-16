package com.antielitz.speedrunwrfetcher.service;

import static java.util.stream.Collectors.joining;

import com.antielitz.speedrunwrfetcher.config.SummaryConfig;
import com.antielitz.speedrunwrfetcher.domain.CategoryVariableValue;
import com.antielitz.speedrunwrfetcher.domain.WorldRecord;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class WorldRecordSummaryFormatter {

  private static final String ENTRY_SEPARATOR = " | ";
  private static final String NO_DATA_TEXT = "No data";

  public String formatSummary(List<SelectedWorldRecord> selectedRecords, SummaryConfig config) {
    String prefix = config.prefix();
    String postfix = config.postfix();
    int maxLength = config.maxLength();

    StringBuilder summary = new StringBuilder();

    for (SelectedWorldRecord selectedRecord : selectedRecords) {
      String entryText = formatEntry(selectedRecord);

      if (!summary.isEmpty()) {
        entryText = ENTRY_SEPARATOR + entryText;
      }

      if (prefix.length() + summary.length() + entryText.length() + postfix.length() > maxLength) {
        break;
      }

      summary.append(entryText);
    }

    if (summary.isEmpty()) {
      summary.append(NO_DATA_TEXT);
    }

    String result = prefix + summary + postfix;
    return truncateToMaxLength(result, maxLength);
  }

  private String formatEntry(SelectedWorldRecord selectedRecord) {
    WorldRecord worldRecord = selectedRecord.record();
    String alias = selectedRecord.alias();

    String recordLabel = buildRecordLabel(worldRecord, alias);
    String playerLabel = buildPlayerLabel(worldRecord);

    return recordLabel + ": " + worldRecord.time() + " by " + playerLabel;
  }

  private String buildRecordLabel(WorldRecord worldRecord, String alias) {
    if (alias != null && !alias.isBlank()) {
      return alias;
    }

    if (worldRecord.variables().isEmpty()) {
      return worldRecord.category().name();
    }

    return worldRecord.category().name()
        + " ("
        + worldRecord.variables().stream().map(CategoryVariableValue::label).collect(joining(", "))
        + ")";
  }

  private String buildPlayerLabel(WorldRecord worldRecord) {
    if (worldRecord.players().isEmpty()) {
      return "?";
    }

    String firstPlayerName = worldRecord.players().get(0);

    if (worldRecord.players().size() > 1) {
      return firstPlayerName + "+";
    }

    return firstPlayerName;
  }

  private String truncateToMaxLength(String value, int maxLength) {
    if (value.length() <= maxLength) {
      return value;
    }

    return value.substring(0, Math.max(0, maxLength));
  }
}
