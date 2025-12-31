package com.example.URL_Shortener_Service.with.Analytics.model.enums;


public enum UserRole {
    USER("User - Can create and manage own URLs"),
    ADMIN("Admin - Full system access");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

