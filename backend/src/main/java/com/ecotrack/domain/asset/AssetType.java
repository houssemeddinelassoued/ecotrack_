package com.ecotrack.domain.asset;

public enum AssetType {
    LAPTOP("Laptop"),
    SERVER("Server");

    private final String databaseValue;

    AssetType(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    public String databaseValue() {
        return databaseValue;
    }
}