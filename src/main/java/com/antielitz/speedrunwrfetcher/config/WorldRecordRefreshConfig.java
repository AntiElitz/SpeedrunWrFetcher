package com.antielitz.speedrunwrfetcher.config;

import com.antielitz.speedrunwrfetcher.domain.Game;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class WorldRecordRefreshConfig {

  private static final List<Game> GAMES =
      List.of(new Game("9d35xw1l", "Factorio"), new Game("ldewr7ed", "Space Age"));

  private static final Set<String> CATEGORY_ID_DENYLIST =
      Set.of(
          "wkp0y6g2", // Hall of Fame (Early Access Runs)
          "5dwzo6ed" // Space Age redirect category in base Factorio leaderboard
          );

  public List<Game> getGames() {
    return GAMES;
  }

  public Set<String> getIgnoredCategoryIds() {
    return CATEGORY_ID_DENYLIST;
  }
}
