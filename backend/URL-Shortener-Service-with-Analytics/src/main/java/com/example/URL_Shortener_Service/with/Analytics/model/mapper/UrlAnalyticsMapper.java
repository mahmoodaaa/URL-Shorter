package com.example.URL_Shortener_Service.with.Analytics.model.mapper;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlAnalyticsResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.UrlAnalytics;
import com.example.URL_Shortener_Service.with.Analytics.service.GeoLocationService;
import com.example.URL_Shortener_Service.with.Analytics.service.UserAgentParserService;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert between UrlAnalytics entity and DTOs
 */
@Component
public class UrlAnalyticsMapper {

    /**
     * Convert analytics data to UrlAnalytics entity
     */
    public UrlAnalytics toEntity(
            Url url,
            String ipAddress,
            String referrer,
            String referrerDomain,
            String userAgent,
            GeoLocationService.LocationData location,
            UserAgentParserService.DeviceInfo deviceInfo
    ) {
        if (url == null) {
            return null;
        }

        return UrlAnalytics.builder()
                .url(url)
                .ipAddress(ipAddress)
                .country(location != null ? location.getCountry() : "Unknown")
                .city(location != null ? location.getCity() : "Unknown")
                .region(location != null ? location.getRegion() : "Unknown")
                .latitude(location != null ? location.getLatitude() : null)
                .longitude(location != null ? location.getLongitude() : null)
                .userAgent(userAgent)
                .deviceType(deviceInfo != null ? deviceInfo.getDeviceType() : "Unknown")
                .browser(deviceInfo != null ? deviceInfo.getBrowser() : "Unknown")
                .operatingSystem(deviceInfo != null ? deviceInfo.getOperatingSystem() : "Unknown")
                .referrer(referrer)
                .referrerDomain(referrerDomain)
                .build();
    }

    /**
     * Convert UrlAnalytics entity to UrlAnalyticsResponse DTO
     */
    public UrlAnalyticsResponse toResponse(UrlAnalytics analytics) {
        if (analytics == null) {
            return null;
        }

        return UrlAnalyticsResponse.builder()
                .id(analytics.getId())
                .country(analytics.getCountry())
                .city(analytics.getCity())
                .region(analytics.getRegion())
                .deviceType(analytics.getDeviceType())
                .browser(analytics.getBrowser())
                .operatingSystem(analytics.getOperatingSystem())
                .referrer(analytics.getReferrer())
                .referrerDomain(analytics.getReferrerDomain())
                .clickedAt(analytics.getClickedAt())
                .build();
    }
}

