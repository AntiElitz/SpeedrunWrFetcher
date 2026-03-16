package com.antielitz.speedrunwrfetcher.domain;

import java.util.List;

public record WorldRecord(
    Game game,
    GameCategory category,
    List<CategoryVariableValue> variables,
    List<String> players,
    String time) {

  public WorldRecord {
    variables = List.copyOf(variables);
    players = List.copyOf(players);
  }
}
