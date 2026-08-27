package com.ecotrack.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 100) String registrationNumber,
        @NotBlank @Pattern(regexp = "[A-Za-z]{2}") String countryCode,
        @Size(max = 100) String industry,
        boolean csrdReportingRequired) {
}