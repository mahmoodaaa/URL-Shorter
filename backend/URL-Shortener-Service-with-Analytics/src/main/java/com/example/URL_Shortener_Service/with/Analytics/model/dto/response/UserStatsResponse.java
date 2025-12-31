package com.example.URL_Shortener_Service.with.Analytics.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatsResponse {
    private Long totalUrls;          // Total number of URLs created
    private Long activeUrls;         // Number of active URLs
    private Long inactiveUrls;       // Number of inactive URLs
    private Long totalClicks;        // Total clicks across all URLs
    
    // Time-based statistics
    private Long urlsCreatedToday;   // URLs created today
    private Long urlsCreatedThisWeek;  // URLs created this week
    private Long urlsCreatedThisMonth; // URLs created this month
}

