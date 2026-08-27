package com.ecotrack.domain.dashboard;

import java.math.BigDecimal;

public record MonthlyEnergyCarbon(
        String month,
        BigDecimal energyKwh,
        BigDecimal carbonKgCo2e) {
}
