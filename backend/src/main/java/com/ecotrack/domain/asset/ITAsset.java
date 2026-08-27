package com.ecotrack.domain.asset;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ITAsset(
        Long id,
        Integer companyId,
        String assetTag,
        AssetType type,
        String hostname,
        String manufacturer,
        String model,
        String cpuModel,
        BigDecimal memoryGb,
        BigDecimal storageGb,
        LocalDate purchaseDate,
        LocalDate commissionDate,
        LocalDate decommissionDate,
        boolean virtual,
        boolean active,
        Instant createdAtUtc) {
}