package com.antielitz.speedrunwrfetcher.api;

import com.antielitz.speedrunwrfetcher.config.SummaryConfig;
import com.antielitz.speedrunwrfetcher.config.SummaryConfigCodec;
import com.antielitz.speedrunwrfetcher.domain.WorldRecord;
import com.antielitz.speedrunwrfetcher.service.SelectedWorldRecord;
import com.antielitz.speedrunwrfetcher.service.WorldRecordCacheService;
import com.antielitz.speedrunwrfetcher.service.WorldRecordSelectionMatcher;
import com.antielitz.speedrunwrfetcher.service.WorldRecordSummaryFormatter;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class WorldRecordController {

  private final WorldRecordCacheService cacheService;
  private final WorldRecordSelectionMatcher selectionMatcher;
  private final WorldRecordSummaryFormatter summaryFormatter;
  private final SummaryConfigCodec configCodec;

  public WorldRecordController(
      WorldRecordCacheService cacheService,
      WorldRecordSelectionMatcher selectionMatcher,
      WorldRecordSummaryFormatter summaryFormatter,
      SummaryConfigCodec configCodec) {
    this.cacheService = cacheService;
    this.selectionMatcher = selectionMatcher;
    this.summaryFormatter = summaryFormatter;
    this.configCodec = configCodec;
  }

  @GetMapping("/api/world-records")
  public List<WorldRecord> getWorldRecords() {
    return cacheService.getRecords();
  }

  @GetMapping("/api/world-records/summary")
  public String getWorldRecordSummary(@RequestParam(required = false) String config) {
    try {
      SummaryConfig summaryConfig = configCodec.decodeOrDefault(config);
      List<SelectedWorldRecord> selectedRecords =
          selectionMatcher.matchSelectedRecords(
              cacheService.getRecords(), summaryConfig.selectedRecords());

      return summaryFormatter.formatSummary(selectedRecords, summaryConfig);
    } catch (IllegalArgumentException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
    }
  }
}
