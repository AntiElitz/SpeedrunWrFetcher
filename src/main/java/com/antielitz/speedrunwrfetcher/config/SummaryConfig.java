package com.antielitz.speedrunwrfetcher.config;

import java.util.List;

public record SummaryConfig(
    Integer maxLength, String prefix, String postfix, List<WorldRecordSelection> selectedRecords) {

  public static final int DEFAULT_MAX_LENGTH = 400;
  public static final String DEFAULT_PREFIX = "";
  public static final String DEFAULT_POSTFIX = "";

  public SummaryConfig {
    if (maxLength == null) {
      maxLength = DEFAULT_MAX_LENGTH;
    }

    if (prefix == null) {
      prefix = DEFAULT_PREFIX;
    }

    if (postfix == null) {
      postfix = DEFAULT_POSTFIX;
    }

    if (selectedRecords == null) {
      selectedRecords = List.of();
    } else {
      selectedRecords = List.copyOf(selectedRecords);
    }

    if (maxLength <= 0) {
      throw new IllegalArgumentException("Summary config maxLength must be greater than 0.");
    }

    for (WorldRecordSelection selection : selectedRecords) {
      if (selection == null) {
        throw new IllegalArgumentException(
            "Summary config selectedRecords must not contain null entries.");
      }
    }
  }
}
