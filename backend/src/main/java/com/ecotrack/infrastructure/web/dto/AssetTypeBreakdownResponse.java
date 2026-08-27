package com.ecotrack.infrastructure.web.dto;

import com.ecotrack.domain.asset.AssetType;
import com.ecotrack.domain.dashboard.AssetTypeBreakdown;

import java.math.BigDecimal;

public record AssetTypeBreakdownResponse(
        AssetType assetType,
        long assetCount,
        BigDecimal energyKwh,
        BigDecimal carbonKgCo2e) {

    public static AssetTypeBreakdownResponse from(AssetTypeBreakdown breakdown) {
        return new AssetTypeBreakdownResponse(
                breakdown.assetType(),
                breakdown.assetCount(),
                breakdown.energyKwh(),
                breakdown.carbonKgCo2e());
    }
}
