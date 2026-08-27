package com.ecotrack.application.dashboard;

import com.ecotrack.common.exception.CompanyNotFoundException;
import com.ecotrack.domain.company.Company;
import com.ecotrack.domain.company.CompanyRepository;
import com.ecotrack.domain.dashboard.CompanyDashboard;
import com.ecotrack.domain.dashboard.DashboardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private DashboardRepository dashboardRepository;

    private DashboardService service;

    private static final Integer COMPANY_ID = 1;

    private Company existingCompany() {
        return new Company(COMPANY_ID, "Eco Corp", "FR-123", "FR", "Technology", true, true, Instant.now());
    }

    @Test
    void getDashboard_throwsCompanyNotFoundException_whenCompanyDoesNotExist() {
        service = new DashboardService(companyRepository, dashboardRepository);
        when(companyRepository.findById(COMPANY_ID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(CompanyNotFoundException.class)
                .isThrownBy(() -> service.getDashboard(COMPANY_ID, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 1)));

        verify(dashboardRepository, never()).getCompanyDashboard(any(), any(), any());
    }

    @Test
    void getDashboard_throwsIllegalArgumentException_whenFromIsAfterTo() {
        service = new DashboardService(companyRepository, dashboardRepository);
        when(companyRepository.findById(COMPANY_ID)).thenReturn(Optional.of(existingCompany()));

        var from = LocalDate.of(2026, 6, 1);
        var to = LocalDate.of(2026, 1, 1);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> service.getDashboard(COMPANY_ID, from, to));

        verify(dashboardRepository, never()).getCompanyDashboard(any(), any(), any());
    }

    @Test
    void getDashboard_delegatesToDashboardRepositoryWithSameParameters_andReturnsResultUnchanged() {
        service = new DashboardService(companyRepository, dashboardRepository);
        when(companyRepository.findById(COMPANY_ID)).thenReturn(Optional.of(existingCompany()));

        var from = LocalDate.of(2026, 1, 1);
        var to = LocalDate.of(2026, 6, 1);
        var expectedDashboard = new CompanyDashboard(
                COMPANY_ID, from, to,
                new BigDecimal("123.45"), new BigDecimal("67.89"),
                List.of(), List.of());
        when(dashboardRepository.getCompanyDashboard(COMPANY_ID, from, to)).thenReturn(expectedDashboard);

        var result = service.getDashboard(COMPANY_ID, from, to);

        verify(dashboardRepository).getCompanyDashboard(eq(COMPANY_ID), eq(from), eq(to));
        assertThat(result).isSameAs(expectedDashboard);
    }

    @Test
    void getDashboard_returnsZeroedDashboardUnchanged_whenPeriodHasNoData() {
        service = new DashboardService(companyRepository, dashboardRepository);
        when(companyRepository.findById(COMPANY_ID)).thenReturn(Optional.of(existingCompany()));

        var from = LocalDate.of(2020, 1, 1);
        var to = LocalDate.of(2020, 1, 31);
        var emptyDashboard = new CompanyDashboard(
                COMPANY_ID, from, to,
                BigDecimal.ZERO, BigDecimal.ZERO,
                List.of(), List.of());
        when(dashboardRepository.getCompanyDashboard(COMPANY_ID, from, to)).thenReturn(emptyDashboard);

        var result = service.getDashboard(COMPANY_ID, from, to);

        assertThat(result).isSameAs(emptyDashboard);
        assertThat(result.totalEnergyKwh()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.totalCarbonKgCo2e()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.assetTypeBreakdown()).isEmpty();
        assertThat(result.monthlyTrend()).isEmpty();
    }

    @Test
    void getDashboard_throwsCompanyNotFoundException_beforeValidatingDates() {
        service = new DashboardService(companyRepository, dashboardRepository);
        when(companyRepository.findById(COMPANY_ID)).thenReturn(Optional.empty());

        var from = LocalDate.of(2026, 6, 1);
        var to = LocalDate.of(2026, 1, 1);

        assertThatExceptionOfType(CompanyNotFoundException.class)
                .isThrownBy(() -> service.getDashboard(COMPANY_ID, from, to));

        verify(dashboardRepository, never()).getCompanyDashboard(any(), any(), any());
    }
}
