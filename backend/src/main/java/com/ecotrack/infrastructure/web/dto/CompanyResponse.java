package com.ecotrack.infrastructure.web.dto;

import com.ecotrack.domain.company.Company;

import java.time.Instant;

public record CompanyResponse(
        Integer id,
        String name,
        String registrationNumber,
        String countryCode,
        String industry,
        boolean csrdReportingRequired,
        boolean active,
        Instant createdAtUtc) {

    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.id(),
                company.name(),
                company.registrationNumber(),
                company.countryCode(),
                company.industry(),
                company.csrdReportingRequired(),
                company.active(),
                company.createdAtUtc());
    }
}