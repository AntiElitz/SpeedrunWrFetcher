package com.antielitz.speedrunwrfetcher.service;

import com.antielitz.speedrunwrfetcher.domain.WorldRecord;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class WorldRecordCacheService {

  private static final Logger log = LoggerFactory.getLogger(WorldRecordCacheService.class);
  private final WorldRecordRefreshService refreshService;
  private volatile List<WorldRecord> cachedRecords = List.of();

  public WorldRecordCacheService(WorldRecordRefreshService refreshService) {
    this.refreshService = refreshService;
  }

  public List<WorldRecord> getRecords() {
    return cachedRecords;
  }

  @Scheduled(initialDelay = 0, fixedRate = 900000)
  public void refreshRecords() {
    try {
      List<WorldRecord> refreshedRecords = refreshService.fetchAllRecords();
      cachedRecords = List.copyOf(refreshedRecords);
      log.info("WR cache refreshed successfully with {} records", cachedRecords.size());
    } catch (Exception e) {
      log.error("Failed to refresh WR cache", e);
    }
  }
}
