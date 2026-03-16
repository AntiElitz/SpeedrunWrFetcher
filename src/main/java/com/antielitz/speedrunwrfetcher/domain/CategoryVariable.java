package com.antielitz.speedrunwrfetcher.domain;

import java.util.List;

public record CategoryVariable(String id, String name, List<CategoryVariableValue> values) {
  public CategoryVariable {
    values = List.copyOf(values);
  }
}
