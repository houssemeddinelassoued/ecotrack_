package com.ecotrack.infrastructure.web.dto;

import com.ecotrack.domain.dashboard.CompanyDashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CompanyDashboardResponse(
        Integer companyId,
        LocalDate from,
        LocalDate to,
        BigDecimal totalEnergyKwh,
        BigDecimal totalCarbonKgCo2e,
        List<AssetTypeBreakdownResponse> assetTypeBreakdown,
        List<MonthlyTrendResponse> monthlyTrend) {

    public static CompanyDashboardResponse from(CompanyDashboard dashboard) {
        return new CompanyDashboardResponse(
                dashboard.companyId(),
                dashboard.from(),
                dashboard.to(),
                dashboard.totalEnergyKwh(),
                dashboard.totalCarbonKgCo2e(),
                dashboard.assetTypeBreakdown().stream().map(AssetTypeBreakdownResponse::from).toList(),
                dashboard.monthlyTrend().stream().map(MonthlyTrendResponse::from).toList());
    }
}
