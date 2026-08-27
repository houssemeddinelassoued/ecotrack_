package com.ecotrack.infrastructure.web.controller;

import com.ecotrack.application.dashboard.GetCompanyDashboardUseCase;
import com.ecotrack.common.exception.CompanyNotFoundException;
import com.ecotrack.domain.asset.AssetType;
import com.ecotrack.domain.dashboard.AssetTypeBreakdown;
import com.ecotrack.domain.dashboard.CompanyDashboard;
import com.ecotrack.domain.dashboard.MonthlyEnergyCarbon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires purs du controller (pas de {@code @WebMvcTest}) : le projet ne dispose pas
 * encore d'infrastructure de test MVC, donc on se limite ici a verifier la logique de resolution
 * des dates par defaut et la delegation au use case. Les codes HTTP (404/400) produits par
 * {@link com.ecotrack.common.exception.ApiExceptionHandler} ne sont pas exerces par ces tests.
 */
@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private GetCompanyDashboardUseCase getCompanyDashboard;

    private static final Integer COMPANY_ID = 1;

    @Test
    void dashboard_delegatesToUseCaseWithProvidedDates_andReturnsMappedResponse() {
        var controller = new DashboardController(getCompanyDashboard);
        var from = LocalDate.of(2026, 1, 1);
        var to = LocalDate.of(2026, 6, 1);
        var dashboard = new CompanyDashboard(
                COMPANY_ID, from, to,
                new BigDecimal("100.00"), new BigDecimal("50.00"),
                List.of(new AssetTypeBreakdown(AssetType.LAPTOP, 3, new BigDecimal("60.00"), new BigDecimal("30.00"))),
                List.of(new MonthlyEnergyCarbon("2026-01", new BigDecimal("100.00"), new BigDecimal("50.00"))));
        when(getCompanyDashboard.getDashboard(COMPANY_ID, from, to)).thenReturn(dashboard);

        var response = controller.dashboard(COMPANY_ID, from, to);

        verify(getCompanyDashboard).getDashboard(eq(COMPANY_ID), eq(from), eq(to));
        assertThat(response.companyId()).isEqualTo(COMPANY_ID);
        assertThat(response.from()).isEqualTo(from);
        assertThat(response.to()).isEqualTo(to);
        assertThat(response.totalEnergyKwh()).isEqualByComparingTo("100.00");
        assertThat(response.totalCarbonKgCo2e()).isEqualByComparingTo("50.00");
        assertThat(response.assetTypeBreakdown()).hasSize(1);
        assertThat(response.assetTypeBreakdown().get(0).assetType()).isEqualTo(AssetType.LAPTOP);
        assertThat(response.monthlyTrend()).hasSize(1);
        assertThat(response.monthlyTrend().get(0).month()).isEqualTo("2026-01");
    }

    @Test
    void dashboard_appliesDefaultLast12Months_whenFromAndToAreNotProvided() {
        var controller = new DashboardController(getCompanyDashboard);
        var emptyDashboard = new CompanyDashboard(
                COMPANY_ID, LocalDate.now().minusMonths(12), LocalDate.now(),
                BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of());
        var captorFrom = ArgumentCaptor.forClass(LocalDate.class);
        var captorTo = ArgumentCaptor.forClass(LocalDate.class);
        when(getCompanyDashboard.getDashboard(eq(COMPANY_ID), captorFrom.capture(), captorTo.capture()))
                .thenReturn(emptyDashboard);

        controller.dashboard(COMPANY_ID, null, null);

        assertThat(captorTo.getValue()).isEqualTo(LocalDate.now());
        assertThat(captorFrom.getValue()).isEqualTo(LocalDate.now().minusMonths(12));
    }

    @Test
    void dashboard_propagatesCompanyNotFoundException_forUnknownCompany() {
        var controller = new DashboardController(getCompanyDashboard);
        var from = LocalDate.of(2026, 1, 1);
        var to = LocalDate.of(2026, 6, 1);
        when(getCompanyDashboard.getDashboard(COMPANY_ID, from, to)).thenThrow(new CompanyNotFoundException(COMPANY_ID));

        assertThatExceptionOfType(CompanyNotFoundException.class)
                .isThrownBy(() -> controller.dashboard(COMPANY_ID, from, to));
    }

    @Test
    void dashboard_propagatesIllegalArgumentException_whenFromIsAfterTo() {
        var controller = new DashboardController(getCompanyDashboard);
        var from = LocalDate.of(2026, 6, 1);
        var to = LocalDate.of(2026, 1, 1);
        when(getCompanyDashboard.getDashboard(COMPANY_ID, from, to))
                .thenThrow(new IllegalArgumentException("La date de debut doit etre anterieure ou egale a la date de fin."));

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> controller.dashboard(COMPANY_ID, from, to));
    }
}
