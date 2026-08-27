package com.ecotrack.domain.consumption;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DailyAssetConsumption(
        Long id,
        Long assetId,
        LocalDate consumptionDate,
        BigDecimal energyKwh,
        BigDecimal carbonKgCo2e,
        BigDecimal averageCpuUtilizationPercent,
        BigDecimal averageMemoryUtilizationPercent,
        BigDecimal networkInGb,
        BigDecimal networkOutGb,
        String dataSource,
        Instant recordedAtUtc) {
}