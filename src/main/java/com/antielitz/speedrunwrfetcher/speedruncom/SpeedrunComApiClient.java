package com.antielitz.speedrunwrfetcher.speedruncom;

import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SpeedrunComApiClient {

  private final RestClient restClient = RestClient.create("https://www.speedrun.com/api/v1");

  public String getCategoriesJson(String gameId) {
    return restClient
        .get()
        .uri(uriBuilder -> uriBuilder.path("/games/{gameId}/categories").build(gameId))
        .retrieve()
        .body(String.class);
  }

  public String getCategoryVariablesJson(String categoryId) {
    return restClient
        .get()
        .uri(uriBuilder -> uriBuilder.path("/categories/{categoryId}/variables").build(categoryId))
        .retrieve()
        .body(String.class);
  }

  public String getWorldRecordJson(
      String gameId, String categoryId, Map<String, String> variableFilters) {
    return restClient
        .get()
        .uri(
            uriBuilder -> {
              var builder =
                  uriBuilder
                      .path("/leaderboards/{gameId}/category/{categoryId}")
                      .queryParam("top", 1)
                      .queryParam("embed", "players");

              for (Map.Entry<String, String> entry : variableFilters.entrySet()) {
                builder.queryParam("var-" + entry.getKey(), entry.getValue());
              }

              return builder.build(gameId, categoryId);
            })
        .retrieve()
        .body(String.class);
  }
}
