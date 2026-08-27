package com.ecotrack.application.company;

import com.ecotrack.domain.company.Company;

public interface CreateCompanyUseCase {

    Company create(CreateCompanyCommand command);

    record CreateCompanyCommand(
            String name,
            String registrationNumber,
            String countryCode,
            String industry,
            boolean csrdReportingRequired) {
    }
}