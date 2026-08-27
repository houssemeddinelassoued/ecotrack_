package com.ecotrack.domain.dashboard;

import com.ecotrack.domain.asset.AssetType;

import java.math.BigDecimal;

public record AssetTypeBreakdown(
        AssetType assetType,
        long assetCount,
        BigDecimal energyKwh,
        BigDecimal carbonKgCo2e) {
}
