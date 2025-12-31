package com.example.URL_Shortener_Service.with.Analytics.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for shortened URL information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlResponse {

    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl; // Full shortened URL (e.g., http://localhost:8080/abc123)
    private String customAlias;
    private String title;
    private Long clickCount;
    private Boolean isActive;
    private Boolean isExpired;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private UserResponse owner;
}

