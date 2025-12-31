package com.example.URL_Shortener_Service.with.Analytics.util;


public final class Constants {

    private Constants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // API Response Messages
    public static final class Messages {
        public static final String URL_CREATED = "Short URL created successfully";
        public static final String URL_DELETED = "URL deactivated successfully";
        public static final String URL_NOT_FOUND = "Short URL not found";
        public static final String USER_REGISTERED = "User registered successfully";
        public static final String LOGIN_SUCCESS = "Login successful";
        public static final String UNAUTHORIZED = "Unauthorized access";
        
        private Messages() {}
    }

    // URL Generation
    public static final class UrlGeneration {
        public static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        public static final int SHORT_CODE_LENGTH = 7;
        public static final int MAX_GENERATION_ATTEMPTS = 10;
        
        private UrlGeneration() {}
    }

    // Pagination
    public static final class Pagination {
        public static final int DEFAULT_PAGE_SIZE = 20;
        public static final int MAX_PAGE_SIZE = 100;
        public static final String DEFAULT_SORT_BY = "createdAt";
        public static final String DEFAULT_SORT_DIRECTION = "DESC";
        
        private Pagination() {}
    }

    // Analytics
    public static final class Analytics {
        public static final int RECENT_CLICKS_LIMIT = 10;
        public static final String UNKNOWN_VALUE = "Unknown";
        public static final String DIRECT_REFERRER = "Direct";
        public static final String LOCAL_LOCATION = "Local";
        
        private Analytics() {}
    }

    // Validation
    public static final class Validation {
        public static final int MIN_PASSWORD_LENGTH = 6;
        public static final int MAX_PASSWORD_LENGTH = 100;
        public static final int MIN_NAME_LENGTH = 2;
        public static final int MAX_NAME_LENGTH = 100;
        public static final int MIN_CUSTOM_ALIAS_LENGTH = 3;
        public static final int MAX_CUSTOM_ALIAS_LENGTH = 20;
        public static final int MAX_URL_LENGTH = 2048;
        
        private Validation() {}
    }
}

