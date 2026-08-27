package com.ecotrack.application.dashboard;

import com.ecotrack.domain.dashboard.CompanyDashboard;

import java.time.LocalDate;

public interface GetCompanyDashboardUseCase {

    CompanyDashboard getDashboard(Integer companyId, LocalDate from, LocalDate to);
}
