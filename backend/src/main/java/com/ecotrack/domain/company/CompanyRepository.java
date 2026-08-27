package com.ecotrack.domain.company;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository {

    Company save(Company company);

    List<Company> findAll();

    Optional<Company> findById(Integer id);
}