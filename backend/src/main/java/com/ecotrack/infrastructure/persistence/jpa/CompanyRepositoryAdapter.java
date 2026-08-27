package com.ecotrack.infrastructure.persistence.jpa;

import com.ecotrack.domain.company.Company;
import com.ecotrack.domain.company.CompanyRepository;
import com.ecotrack.infrastructure.persistence.jpa.repository.SpringDataCompanyRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CompanyRepositoryAdapter implements CompanyRepository {

    private final SpringDataCompanyRepository repository;
    private final CompanyPersistenceMapper mapper;

    public CompanyRepositoryAdapter(SpringDataCompanyRepository repository, CompanyPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Company save(Company company) {
        return mapper.toDomain(repository.save(mapper.toEntity(company)));
    }

    @Override
    public List<Company> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Company> findById(Integer id) {
        return repository.findById(id).map(mapper::toDomain);
    }
}