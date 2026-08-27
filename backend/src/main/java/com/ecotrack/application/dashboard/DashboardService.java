package com.ecotrack.application.dashboard;

import com.ecotrack.common.exception.CompanyNotFoundException;
import com.ecotrack.domain.company.CompanyRepository;
import com.ecotrack.domain.dashboard.CompanyDashboard;
import com.ecotrack.domain.dashboard.DashboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class DashboardService implements GetCompanyDashboardUseCase {

    private final CompanyRepository companyRepository;
    private final DashboardRepository dashboardRepository;

    public DashboardService(CompanyRepository companyRepository, DashboardRepository dashboardRepository) {
        this.companyRepository = companyRepository;
        this.dashboardRepository = dashboardRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDashboard getDashboard(Integer companyId, LocalDate from, LocalDate to) {
        companyRepository.findById(companyId)
                .orElseThrow(() -> new CompanyNotFoundException(companyId));
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("La date de debut doit etre anterieure ou egale a la date de fin.");
        }
        return dashboardRepository.getCompanyDashboard(companyId, from, to);
    }
}
