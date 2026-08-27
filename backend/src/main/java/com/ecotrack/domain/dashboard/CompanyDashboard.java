package com.ecotrack.domain.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CompanyDashboard(
        Integer companyId,
        LocalDate from,
        LocalDate to,
        BigDecimal totalEnergyKwh,
        BigDecimal totalCarbonKgCo2e,
        List<AssetTypeBreakdown> assetTypeBreakdown,
        List<MonthlyEnergyCarbon> monthlyTrend) {
}
