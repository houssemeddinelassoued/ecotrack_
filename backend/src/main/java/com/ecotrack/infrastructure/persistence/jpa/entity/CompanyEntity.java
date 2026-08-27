package com.ecotrack.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "Company", schema = "dbo")
public class CompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CompanyID")
    private Integer id;

    @Column(name = "CompanyName", nullable = false, length = 200)
    private String name;

    @Column(name = "RegistrationNumber", length = 100)
    private String registrationNumber;

    @Column(name = "CountryCode", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "Industry", length = 100)
    private String industry;

    @Column(name = "CsrdReportingRequired", nullable = false)
    private boolean csrdReportingRequired;

    @Column(name = "IsActive", nullable = false)
    private boolean active;

    @Column(name = "CreatedAtUtc", nullable = false)
    private Instant createdAtUtc;

    protected CompanyEntity() {
    }

    public CompanyEntity(Integer id, String name, String registrationNumber, String countryCode,
                         String industry, boolean csrdReportingRequired, boolean active, Instant createdAtUtc) {
        this.id = id;
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.countryCode = countryCode;
        this.industry = industry;
        this.csrdReportingRequired = csrdReportingRequired;
        this.active = active;
        this.createdAtUtc = createdAtUtc;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getIndustry() {
        return industry;
    }

    public boolean isCsrdReportingRequired() {
        return csrdReportingRequired;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }
}