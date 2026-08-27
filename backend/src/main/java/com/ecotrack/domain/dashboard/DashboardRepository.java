package com.ecotrack.domain.dashboard;

import java.time.LocalDate;

public interface DashboardRepository {

    CompanyDashboard getCompanyDashboard(Integer companyId, LocalDate from, LocalDate to);
}
