package com.ecotrack.infrastructure.persistence.jpa.repository;

import com.ecotrack.infrastructure.persistence.jpa.entity.CompanyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCompanyRepository extends JpaRepository<CompanyEntity, Integer> {
}