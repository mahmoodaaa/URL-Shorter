package com.example.URL_Shortener_Service.with.Analytics.model.enums;


public enum DeviceType {
    MOBILE("Mobile Device"),
    TABLET("Tablet"),
    DESKTOP("Desktop Computer"),
    UNKNOWN("Unknown Device");

    private final String description;

    DeviceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }


    public static DeviceType fromString(String value) {
        if (value == null || value.isEmpty()) {
            return UNKNOWN;
        }
        try {
            return DeviceType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}

