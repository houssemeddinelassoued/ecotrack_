package com.ecotrack.infrastructure.persistence.jpa;

import com.ecotrack.domain.company.Company;
import com.ecotrack.infrastructure.persistence.jpa.entity.CompanyEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyPersistenceMapper {

    Company toDomain(CompanyEntity entity);

    CompanyEntity toEntity(Company company);
}