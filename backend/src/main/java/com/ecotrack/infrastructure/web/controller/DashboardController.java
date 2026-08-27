package com.ecotrack.infrastructure.web.controller;

import com.ecotrack.application.dashboard.GetCompanyDashboardUseCase;
import com.ecotrack.infrastructure.web.dto.CompanyDashboardResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/companies/{companyId}")
public class DashboardController {

    private final GetCompanyDashboardUseCase getCompanyDashboard;

    public DashboardController(GetCompanyDashboardUseCase getCompanyDashboard) {
        this.getCompanyDashboard = getCompanyDashboard;
    }

    @GetMapping("/dashboard")
    public CompanyDashboardResponse dashboard(
            @PathVariable Integer companyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate resolvedTo = to != null ? to : LocalDate.now();
        LocalDate resolvedFrom = from != null ? from : resolvedTo.minusMonths(12);
        return CompanyDashboardResponse.from(getCompanyDashboard.getDashboard(companyId, resolvedFrom, resolvedTo));
    }
}
