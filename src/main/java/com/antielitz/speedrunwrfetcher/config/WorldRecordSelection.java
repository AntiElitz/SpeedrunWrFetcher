package com.antielitz.speedrunwrfetcher.config;

import java.util.List;

public record WorldRecordSelection(
    String gameId, String categoryId, List<String> categoryVariableValueIds, String alias) {

  public WorldRecordSelection {
    if (categoryVariableValueIds == null) {
      categoryVariableValueIds = List.of();
    } else {
      categoryVariableValueIds = List.copyOf(categoryVariableValueIds);
    }

    if (alias == null) {
      alias = "";
    }

    if (gameId == null || gameId.isBlank()) {
      throw new IllegalArgumentException("World record selection gameId must not be blank.");
    }

    if (categoryId == null || categoryId.isBlank()) {
      throw new IllegalArgumentException("World record selection categoryId must not be blank.");
    }

    for (String valueId : categoryVariableValueIds) {
      if (valueId == null || valueId.isBlank()) {
        throw new IllegalArgumentException(
            "World record selection categoryVariableValueIds must not contain null or blank entries.");
      }
    }
  }
}
