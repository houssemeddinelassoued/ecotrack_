package com.ecotrack.application.company;

import com.ecotrack.domain.company.Company;
import com.ecotrack.domain.company.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CompanyService implements CreateCompanyUseCase, ListCompaniesUseCase {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional
    public Company create(CreateCompanyCommand command) {
        var company = new Company(
                null,
                command.name(),
                command.registrationNumber(),
                command.countryCode().toUpperCase(),
                command.industry(),
                command.csrdReportingRequired(),
                true,
                Instant.now());
        return companyRepository.save(company);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Company> list() {
        return companyRepository.findAll();
    }

}