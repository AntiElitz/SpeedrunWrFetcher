package com.antielitz.speedrunwrfetcher.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class SummaryConfigCodec {

  private final ObjectMapper objectMapper = new ObjectMapper();

  public SummaryConfig decodeOrDefault(String encodedConfig) {
    if (encodedConfig == null || encodedConfig.isBlank()) {
      return new SummaryConfig(null, null, null, null);
    }

    try {
      byte[] decodedBytes = Base64.getDecoder().decode(encodedConfig);
      String json = new String(decodedBytes, StandardCharsets.UTF_8);
      return objectMapper.readValue(json, SummaryConfig.class);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid summary config.", e);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to decode summary config.", e);
    }
  }
}
