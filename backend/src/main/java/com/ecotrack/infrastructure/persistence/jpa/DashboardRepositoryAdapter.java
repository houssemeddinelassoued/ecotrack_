package com.ecotrack.infrastructure.persistence.jpa;

import com.ecotrack.domain.asset.AssetType;
import com.ecotrack.domain.dashboard.AssetTypeBreakdown;
import com.ecotrack.domain.dashboard.CompanyDashboard;
import com.ecotrack.domain.dashboard.DashboardRepository;
import com.ecotrack.domain.dashboard.MonthlyEnergyCarbon;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Repository
public class DashboardRepositoryAdapter implements DashboardRepository {

    private static final String BREAKDOWN_QUERY = """
            SELECT a.AssetType AS assetType, COUNT(DISTINCT a.AssetID) AS assetCount,
                   SUM(d.EnergyKwh) AS energyKwh, SUM(d.CarbonKgCo2e) AS carbonKgCo2e
            FROM dbo.ITAsset a
            JOIN dbo.DailyAssetConsumption d ON d.AssetID = a.AssetID
            WHERE a.CompanyID = :companyId AND d.ConsumptionDate BETWEEN :fromDate AND :toDate
            GROUP BY a.AssetType
            """;

    private static final String MONTHLY_TREND_QUERY = """
            SELECT FORMAT(d.ConsumptionDate, 'yyyy-MM') AS yearMonth,
                   SUM(d.EnergyKwh) AS energyKwh, SUM(d.CarbonKgCo2e) AS carbonKgCo2e
            FROM dbo.ITAsset a
            JOIN dbo.DailyAssetConsumption d ON d.AssetID = a.AssetID
            WHERE a.CompanyID = :companyId AND d.ConsumptionDate BETWEEN :fromDate AND :toDate
            GROUP BY FORMAT(d.ConsumptionDate, 'yyyy-MM')
            ORDER BY yearMonth
            """;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public CompanyDashboard getCompanyDashboard(Integer companyId, LocalDate from, LocalDate to) {
        List<AssetTypeBreakdown> breakdown = fetchBreakdown(companyId, from, to);
        List<MonthlyEnergyCarbon> monthlyTrend = fetchMonthlyTrend(companyId, from, to);

        BigDecimal totalEnergy = breakdown.stream()
                .map(AssetTypeBreakdown::energyKwh)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCarbon = breakdown.stream()
                .map(AssetTypeBreakdown::carbonKgCo2e)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CompanyDashboard(companyId, from, to, totalEnergy, totalCarbon, breakdown, monthlyTrend);
    }

    private List<AssetTypeBreakdown> fetchBreakdown(Integer companyId, LocalDate from, LocalDate to) {
        return executeCompanyPeriodQuery(BREAKDOWN_QUERY, companyId, from, to).stream()
                .map(row -> new AssetTypeBreakdown(
                        parseAssetType((String) row[0]),
                        ((Number) row[1]).longValue(),
                        toBigDecimal(row[2]),
                        toBigDecimal(row[3])))
                .toList();
    }

    private List<MonthlyEnergyCarbon> fetchMonthlyTrend(Integer companyId, LocalDate from, LocalDate to) {
        return executeCompanyPeriodQuery(MONTHLY_TREND_QUERY, companyId, from, to).stream()
                .map(row -> new MonthlyEnergyCarbon(
                        (String) row[0],
                        toBigDecimal(row[1]),
                        toBigDecimal(row[2])))
                .toList();
    }

    @SuppressWarnings("unchecked")
    private List<Object[]> executeCompanyPeriodQuery(String sql, Integer companyId, LocalDate from, LocalDate to) {
        return entityManager.createNativeQuery(sql)
                .setParameter("companyId", companyId)
                .setParameter("fromDate", Date.valueOf(from))
                .setParameter("toDate", Date.valueOf(to))
                .getResultList();
    }

    private static AssetType parseAssetType(String databaseValue) {
        return Arrays.stream(AssetType.values())
                .filter(type -> type.databaseValue().equalsIgnoreCase(databaseValue))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Type d'actif inconnu: " + databaseValue));
    }

    private static BigDecimal toBigDecimal(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }
}
