package com.ecotrack.domain.consumption;

import java.time.LocalDate;
import java.util.List;

public interface DailyAssetConsumptionRepository {

    DailyAssetConsumption save(DailyAssetConsumption consumption);

    List<DailyAssetConsumption> findByAssetIdAndPeriod(Long assetId, LocalDate from, LocalDate to);
}