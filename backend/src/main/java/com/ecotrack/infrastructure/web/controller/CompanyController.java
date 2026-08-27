package com.ecotrack.infrastructure.web.controller;

import com.ecotrack.application.company.CreateCompanyUseCase;
import com.ecotrack.application.company.CreateCompanyUseCase.CreateCompanyCommand;
import com.ecotrack.application.company.ListCompaniesUseCase;
import com.ecotrack.infrastructure.web.dto.CompanyResponse;
import com.ecotrack.infrastructure.web.dto.CreateCompanyRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CreateCompanyUseCase createCompany;
    private final ListCompaniesUseCase listCompanies;

    public CompanyController(CreateCompanyUseCase createCompany, ListCompaniesUseCase listCompanies) {
        this.createCompany = createCompany;
        this.listCompanies = listCompanies;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyResponse create(@Valid @RequestBody CreateCompanyRequest request) {
        var command = new CreateCompanyCommand(
                request.name(),
                request.registrationNumber(),
                request.countryCode(),
                request.industry(),
                request.csrdReportingRequired());
        return CompanyResponse.from(createCompany.create(command));
    }

    @GetMapping
    public List<CompanyResponse> list() {
        return listCompanies.list().stream().map(CompanyResponse::from).toList();
    }
}