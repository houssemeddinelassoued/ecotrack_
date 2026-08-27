package com.ecotrack.domain.asset;

import java.time.Instant;
import java.time.LocalDate;

public record AssetAssignment(
        Long id,
        Long assetId,
        Long employeeId,
        LocalDate assignedFromDate,
        LocalDate assignedToDate,
        String note,
        Instant createdAtUtc) {
}