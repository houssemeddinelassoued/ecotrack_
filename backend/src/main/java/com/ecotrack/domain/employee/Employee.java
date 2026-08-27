package com.ecotrack.domain.employee;

import java.time.Instant;
import java.time.LocalDate;

public record Employee(
        Long id,
        Integer companyId,
        String email,
        String firstName,
        String lastName,
        String jobTitle,
        String department,
        LocalDate hiredDate,
        boolean active,
        Instant createdAtUtc) {
}