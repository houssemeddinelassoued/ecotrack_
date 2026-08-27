package com.ecotrack.application.company;

import com.ecotrack.application.company.CreateCompanyUseCase.CreateCompanyCommand;
import com.ecotrack.domain.company.Company;
import com.ecotrack.domain.company.CompanyRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CompanyServiceTest {

    @Test
    void createsAnActiveCompanyWithNormalizedCountryCode() {
        var repository = new InMemoryCompanyRepository();
        var service = new CompanyService(repository);

        var created = service.create(new CreateCompanyCommand("Eco Corp", "FR-123", "fr", "Technology", true));

        assertThat(created.id()).isEqualTo(1);
        assertThat(created.countryCode()).isEqualTo("FR");
        assertThat(created.active()).isTrue();
        assertThat(service.list()).containsExactly(created);
    }

    private static final class InMemoryCompanyRepository implements CompanyRepository {

        private final List<Company> companies = new ArrayList<>();

        @Override
        public Company save(Company company) {
            var saved = new Company(
                    companies.size() + 1,
                    company.name(),
                    company.registrationNumber(),
                    company.countryCode(),
                    company.industry(),
                    company.csrdReportingRequired(),
                    company.active(),
                    company.createdAtUtc());
            companies.add(saved);
            return saved;
        }

        @Override
        public List<Company> findAll() {
            return List.copyOf(companies);
        }

        @Override
        public Optional<Company> findById(Integer id) {
            return companies.stream().filter(company -> company.id().equals(id)).findFirst();
        }
    }
}