package com.bankapp.model;

public enum ClientType {
    INDIVIDUAL("физическое лицо"),
    LEGAL("юридическое лицо");

    private final String description;

    ClientType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}