package com.ecotrack.domain.company;

import java.time.Instant;

public record Company(
        Integer id,
        String name,
        String registrationNumber,
        String countryCode,
        String industry,
        boolean csrdReportingRequired,
        boolean active,
        Instant createdAtUtc) {
}