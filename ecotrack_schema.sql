SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

/*
    EcoTrack MVP - SQL Server relational model
    Scope:
    1) Client companies
    2) Employees
    3) IT assets (laptops, servers) and assignments
    4) Daily energy and carbon consumption history
*/

IF OBJECT_ID('dbo.DailyAssetConsumption', 'U') IS NOT NULL DROP TABLE dbo.DailyAssetConsumption;
IF OBJECT_ID('dbo.AssetAssignment', 'U') IS NOT NULL DROP TABLE dbo.AssetAssignment;
IF OBJECT_ID('dbo.ITAsset', 'U') IS NOT NULL DROP TABLE dbo.ITAsset;
IF OBJECT_ID('dbo.Employee', 'U') IS NOT NULL DROP TABLE dbo.Employee;
IF OBJECT_ID('dbo.Company', 'U') IS NOT NULL DROP TABLE dbo.Company;
GO

CREATE TABLE dbo.Company
(
    CompanyID                INT IDENTITY(1,1) NOT NULL,
    CompanyName              NVARCHAR(200) NOT NULL,
    RegistrationNumber       NVARCHAR(100) NULL,
    CountryCode              CHAR(2) NOT NULL,
    Industry                 NVARCHAR(100) NULL,
    CsrdReportingRequired    BIT NOT NULL CONSTRAINT DF_Company_CsrdReportingRequired DEFAULT (0),
    IsActive                 BIT NOT NULL CONSTRAINT DF_Company_IsActive DEFAULT (1),
    CreatedAtUtc             DATETIME2(3) NOT NULL CONSTRAINT DF_Company_CreatedAtUtc DEFAULT (SYSUTCDATETIME()),
    CONSTRAINT PK_Company PRIMARY KEY CLUSTERED (CompanyID),
    CONSTRAINT CK_Company_CountryCode CHECK (CountryCode LIKE '[A-Z][A-Z]')
);
GO

CREATE UNIQUE NONCLUSTERED INDEX IX_Company_RegistrationNumber_NotNull
ON dbo.Company (RegistrationNumber)
WHERE RegistrationNumber IS NOT NULL;
GO

CREATE TABLE dbo.Employee
(
    EmployeeID               BIGINT IDENTITY(1,1) NOT NULL,
    CompanyID                INT NOT NULL,
    Email                    NVARCHAR(200) NOT NULL,
    FirstName                NVARCHAR(100) NOT NULL,
    LastName                 NVARCHAR(100) NOT NULL,
    JobTitle                 NVARCHAR(150) NULL,
    Department               NVARCHAR(100) NULL,
    HiredDate                DATE NULL,
    IsActive                 BIT NOT NULL CONSTRAINT DF_Employee_IsActive DEFAULT (1),
    CreatedAtUtc             DATETIME2(3) NOT NULL CONSTRAINT DF_Employee_CreatedAtUtc DEFAULT (SYSUTCDATETIME()),
    CONSTRAINT PK_Employee PRIMARY KEY CLUSTERED (EmployeeID),
    CONSTRAINT FK_Employee_Company FOREIGN KEY (CompanyID) REFERENCES dbo.Company(CompanyID),
    CONSTRAINT UQ_Employee_Company_Email UNIQUE (CompanyID, Email)
);
GO

CREATE TABLE dbo.ITAsset
(
    AssetID                  BIGINT IDENTITY(1,1) NOT NULL,
    CompanyID                INT NOT NULL,
    AssetTag                 NVARCHAR(100) NOT NULL,
    AssetType                VARCHAR(20) NOT NULL,
    Hostname                 NVARCHAR(150) NULL,
    Manufacturer             NVARCHAR(100) NULL,
    Model                    NVARCHAR(100) NULL,
    CpuModel                 NVARCHAR(100) NULL,
    MemoryGb                 DECIMAL(10,2) NULL,
    StorageGb                DECIMAL(10,2) NULL,
    PurchaseDate             DATE NULL,
    CommissionDate           DATE NULL,
    DecommissionDate         DATE NULL,
    IsVirtual                BIT NOT NULL CONSTRAINT DF_ITAsset_IsVirtual DEFAULT (0),
    IsActive                 BIT NOT NULL CONSTRAINT DF_ITAsset_IsActive DEFAULT (1),
    CreatedAtUtc             DATETIME2(3) NOT NULL CONSTRAINT DF_ITAsset_CreatedAtUtc DEFAULT (SYSUTCDATETIME()),
    CONSTRAINT PK_ITAsset PRIMARY KEY CLUSTERED (AssetID),
    CONSTRAINT FK_ITAsset_Company FOREIGN KEY (CompanyID) REFERENCES dbo.Company(CompanyID),
    CONSTRAINT UQ_ITAsset_Company_AssetTag UNIQUE (CompanyID, AssetTag),
    CONSTRAINT CK_ITAsset_AssetType CHECK (AssetType IN ('Laptop', 'Server')),
    CONSTRAINT CK_ITAsset_MemoryGb CHECK (MemoryGb IS NULL OR MemoryGb >= 0),
    CONSTRAINT CK_ITAsset_StorageGb CHECK (StorageGb IS NULL OR StorageGb >= 0),
    CONSTRAINT CK_ITAsset_DateRange CHECK (DecommissionDate IS NULL OR CommissionDate IS NULL OR DecommissionDate >= CommissionDate)
);
GO

CREATE TABLE dbo.AssetAssignment
(
    AssignmentID             BIGINT IDENTITY(1,1) NOT NULL,
    AssetID                  BIGINT NOT NULL,
    EmployeeID               BIGINT NULL,
    AssignedFromDate         DATE NOT NULL,
    AssignedToDate           DATE NULL,
    AssignmentNote           NVARCHAR(300) NULL,
    CreatedAtUtc             DATETIME2(3) NOT NULL CONSTRAINT DF_AssetAssignment_CreatedAtUtc DEFAULT (SYSUTCDATETIME()),
    CONSTRAINT PK_AssetAssignment PRIMARY KEY CLUSTERED (AssignmentID),
    CONSTRAINT FK_AssetAssignment_Asset FOREIGN KEY (AssetID) REFERENCES dbo.ITAsset(AssetID),
    CONSTRAINT FK_AssetAssignment_Employee FOREIGN KEY (EmployeeID) REFERENCES dbo.Employee(EmployeeID),
    CONSTRAINT CK_AssetAssignment_DateRange CHECK (AssignedToDate IS NULL OR AssignedToDate >= AssignedFromDate)
);
GO

CREATE TABLE dbo.DailyAssetConsumption
(
    ConsumptionID            BIGINT IDENTITY(1,1) NOT NULL,
    AssetID                  BIGINT NOT NULL,
    ConsumptionDate          DATE NOT NULL,
    EnergyKwh                DECIMAL(12,4) NOT NULL,
    CarbonKgCo2e             DECIMAL(12,4) NOT NULL,
    AvgCpuUtilizationPct     DECIMAL(5,2) NULL,
    AvgMemoryUtilizationPct  DECIMAL(5,2) NULL,
    NetworkInGb              DECIMAL(12,3) NULL,
    NetworkOutGb             DECIMAL(12,3) NULL,
    DataSource               NVARCHAR(100) NULL,
    RecordedAtUtc            DATETIME2(3) NOT NULL CONSTRAINT DF_DailyAssetConsumption_RecordedAtUtc DEFAULT (SYSUTCDATETIME()),
    CONSTRAINT PK_DailyAssetConsumption PRIMARY KEY CLUSTERED (ConsumptionID),
    CONSTRAINT FK_DailyAssetConsumption_Asset FOREIGN KEY (AssetID) REFERENCES dbo.ITAsset(AssetID),
    CONSTRAINT UQ_DailyAssetConsumption_Asset_Date UNIQUE (AssetID, ConsumptionDate),
    CONSTRAINT CK_DailyAssetConsumption_Energy CHECK (EnergyKwh >= 0),
    CONSTRAINT CK_DailyAssetConsumption_Carbon CHECK (CarbonKgCo2e >= 0),
    CONSTRAINT CK_DailyAssetConsumption_CpuPct CHECK (AvgCpuUtilizationPct IS NULL OR (AvgCpuUtilizationPct >= 0 AND AvgCpuUtilizationPct <= 100)),
    CONSTRAINT CK_DailyAssetConsumption_MemPct CHECK (AvgMemoryUtilizationPct IS NULL OR (AvgMemoryUtilizationPct >= 0 AND AvgMemoryUtilizationPct <= 100)),
    CONSTRAINT CK_DailyAssetConsumption_NetworkIn CHECK (NetworkInGb IS NULL OR NetworkInGb >= 0),
    CONSTRAINT CK_DailyAssetConsumption_NetworkOut CHECK (NetworkOutGb IS NULL OR NetworkOutGb >= 0)
);
GO

/*
    Nonclustered indexes optimized for dashboard reads
*/

CREATE NONCLUSTERED INDEX IX_Employee_Company_IsActive
ON dbo.Employee (CompanyID, IsActive)
INCLUDE (EmployeeID, FirstName, LastName, Email, Department, JobTitle);
GO

CREATE NONCLUSTERED INDEX IX_ITAsset_Company_Type_Active
ON dbo.ITAsset (CompanyID, AssetType, IsActive)
INCLUDE (AssetID, AssetTag, Hostname, Manufacturer, Model, CpuModel, MemoryGb, StorageGb);
GO

CREATE NONCLUSTERED INDEX IX_AssetAssignment_Asset_Current
ON dbo.AssetAssignment (AssetID, AssignedToDate)
INCLUDE (EmployeeID, AssignedFromDate);
GO

CREATE UNIQUE NONCLUSTERED INDEX IX_AssetAssignment_Asset_OpenAssignment
ON dbo.AssetAssignment (AssetID)
WHERE AssignedToDate IS NULL;
GO

CREATE NONCLUSTERED INDEX IX_AssetAssignment_Employee_Current
ON dbo.AssetAssignment (EmployeeID, AssignedToDate)
INCLUDE (AssetID, AssignedFromDate);
GO

CREATE NONCLUSTERED INDEX IX_DailyAssetConsumption_Date_Asset
ON dbo.DailyAssetConsumption (ConsumptionDate, AssetID)
INCLUDE (EnergyKwh, CarbonKgCo2e, AvgCpuUtilizationPct, AvgMemoryUtilizationPct, NetworkInGb, NetworkOutGb);
GO

CREATE NONCLUSTERED INDEX IX_DailyAssetConsumption_Asset_DateDesc
ON dbo.DailyAssetConsumption (AssetID, ConsumptionDate DESC)
INCLUDE (EnergyKwh, CarbonKgCo2e, AvgCpuUtilizationPct, AvgMemoryUtilizationPct, NetworkInGb, NetworkOutGb, DataSource, RecordedAtUtc);
GO
