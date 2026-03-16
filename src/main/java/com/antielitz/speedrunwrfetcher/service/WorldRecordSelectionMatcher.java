package com.antielitz.speedrunwrfetcher.service;

import com.antielitz.speedrunwrfetcher.config.WorldRecordSelection;
import com.antielitz.speedrunwrfetcher.domain.CategoryVariableValue;
import com.antielitz.speedrunwrfetcher.domain.WorldRecord;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class WorldRecordSelectionMatcher {

  public List<SelectedWorldRecord> matchSelectedRecords(
      List<WorldRecord> cachedRecords, List<WorldRecordSelection> requestedRecords) {

    List<SelectedWorldRecord> selectedRecords = new ArrayList<>();

    if (requestedRecords.isEmpty()) {
      for (WorldRecord cachedRecord : cachedRecords) {
        selectedRecords.add(new SelectedWorldRecord(cachedRecord, null));
      }
    } else {
      for (WorldRecordSelection requestedRecord : requestedRecords) {
        WorldRecord matchedCachedRecord = findMatchingCachedRecord(cachedRecords, requestedRecord);
        selectedRecords.add(new SelectedWorldRecord(matchedCachedRecord, requestedRecord.alias()));
      }
    }

    return selectedRecords;
  }

  private WorldRecord findMatchingCachedRecord(
      List<WorldRecord> cachedRecords, WorldRecordSelection requestedRecord) {
    for (WorldRecord cachedRecord : cachedRecords) {
      if (selectionMatchesRecord(requestedRecord, cachedRecord)) {
        return cachedRecord;
      }
    }

    throw new IllegalArgumentException(
        "No cached world record matched selection: "
            + requestedRecord.gameId()
            + "/"
            + requestedRecord.categoryId()
            + " values="
            + requestedRecord.categoryVariableValueIds());
  }

  private boolean selectionMatchesRecord(
      WorldRecordSelection requestedRecord, WorldRecord cachedRecord) {

    if (!cachedRecord.game().id().equals(requestedRecord.gameId())) {
      return false;
    }

    if (!cachedRecord.category().id().equals(requestedRecord.categoryId())) {
      return false;
    }

    for (String requestedId : requestedRecord.categoryVariableValueIds()) {
      if (!recordContainsVariableValue(cachedRecord, requestedId)) {
        return false;
      }
    }

    return true;
  }

  private boolean recordContainsVariableValue(WorldRecord record, String variableValueId) {
    for (CategoryVariableValue variable : record.variables()) {
      if (variable.id().equals(variableValueId)) {
        return true;
      }
    }
    return false;
  }
}
