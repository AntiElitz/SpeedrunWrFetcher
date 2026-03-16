package com.antielitz.speedrunwrfetcher.service;

import com.antielitz.speedrunwrfetcher.domain.WorldRecord;

public record SelectedWorldRecord(WorldRecord record, String alias) {}
