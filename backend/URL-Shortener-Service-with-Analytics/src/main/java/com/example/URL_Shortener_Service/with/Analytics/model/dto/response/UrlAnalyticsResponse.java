package com.example.URL_Shortener_Service.with.Analytics.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlAnalyticsResponse {

    private Long id;
    private String country;
    private String city;
    private String region;
    private String deviceType;
    private String browser;
    private String operatingSystem;
    private String referrer;
    private String referrerDomain;
    private LocalDateTime clickedAt;
}

