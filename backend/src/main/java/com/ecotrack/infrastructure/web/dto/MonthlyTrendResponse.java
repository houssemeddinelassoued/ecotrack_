package com.ecotrack.infrastructure.web.dto;

import com.ecotrack.domain.dashboard.MonthlyEnergyCarbon;

import java.math.BigDecimal;

public record MonthlyTrendResponse(
        String month,
        BigDecimal energyKwh,
        BigDecimal carbonKgCo2e) {

    public static MonthlyTrendResponse from(MonthlyEnergyCarbon monthly) {
        return new MonthlyTrendResponse(monthly.month(), monthly.energyKwh(), monthly.carbonKgCo2e());
    }
}
