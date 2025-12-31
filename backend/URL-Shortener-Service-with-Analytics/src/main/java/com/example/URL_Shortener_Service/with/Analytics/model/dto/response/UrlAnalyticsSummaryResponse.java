package com.example.URL_Shortener_Service.with.Analytics.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for aggregated URL analytics summary
 * Provides overview statistics for a shortened URL
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlAnalyticsSummaryResponse {

    private Long urlId;
    private String shortCode;
    private String originalUrl;
    private Long totalClicks;

    // Geographic Distribution
    private Map<String, Long> clicksByCountry; // Country -> count
    private Map<String, Long> clicksByCity;    // City -> count

    // Device Distribution
    private Map<String, Long> clicksByDevice;  // MOBILE/DESKTOP/TABLET -> count
    private Map<String, Long> clicksByBrowser; // Browser name -> count
    private Map<String, Long> clicksByOS;      // Operating System -> count

    // Traffic Sources
    private Map<String, Long> clicksByReferrer; // Referrer domain -> count

    // Time-based Analytics
    private Map<String, Long> clicksByDate; // Date -> count
    private Map<String, Long> clicksByHour; // Hour -> count

    // Recent Clicks
    private List<UrlAnalyticsResponse> recentClicks;
}

