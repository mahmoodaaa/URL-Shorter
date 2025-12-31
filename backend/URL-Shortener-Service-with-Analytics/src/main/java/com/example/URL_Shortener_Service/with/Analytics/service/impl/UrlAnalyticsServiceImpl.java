package com.example.URL_Shortener_Service.with.Analytics.service.impl;

import com.example.URL_Shortener_Service.with.Analytics.exception.RecordNotFoundExciption;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlAnalyticsResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlAnalyticsSummaryResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.UrlAnalytics;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.model.mapper.UrlAnalyticsMapper;
import com.example.URL_Shortener_Service.with.Analytics.repository.UrlAnalyticsRepository;
import com.example.URL_Shortener_Service.with.Analytics.repository.UrlRepository;
import com.example.URL_Shortener_Service.with.Analytics.service.GeoLocationService;
import com.example.URL_Shortener_Service.with.Analytics.service.IUrlAnalyticsService;
import com.example.URL_Shortener_Service.with.Analytics.service.UserAgentParserService;
import com.example.URL_Shortener_Service.with.Analytics.util.Constants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class UrlAnalyticsServiceImpl implements IUrlAnalyticsService {

    private final UrlAnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;
    private final GeoLocationService geoLocationService;
    private final UserAgentParserService userAgentParserService;
    private final UrlAnalyticsMapper analyticsMapper;

    @Override
    @Transactional
    public void trackClick(Url url, HttpServletRequest request) {
        log.info("Tracking click for short code: {}", url.getShortCode());

        // Extract request data
        String ipAddress = extractIpAddress(request);
        String referrer = request.getHeader("Referer");
        String referrerDomain = extractDomain(referrer);
        String userAgent = request.getHeader("User-Agent");

        // Get location and device info
        GeoLocationService.LocationData location = geoLocationService.getLocation(ipAddress);
        UserAgentParserService.DeviceInfo deviceInfo = userAgentParserService.parseUserAgent(userAgent);

        // Use mapper to create analytics entity
        UrlAnalytics analytics = analyticsMapper.toEntity(
                url,
                ipAddress,
                referrer,
                referrerDomain,
                userAgent,
                location,
                deviceInfo
        );

        analyticsRepository.save(analytics);
        log.debug("Click tracked successfully for URL: {}", url.getShortCode());
    }

    @Override
    @Transactional(readOnly = true)
    public UrlAnalyticsSummaryResponse getAnalyticsSummary(Long urlId, User user) {
        log.debug("Fetching analytics summary for URL ID: {} and user: {}", urlId, user.getEmail());
        
        Url url = urlRepository.findById(urlId)
                .orElseThrow(() -> new RecordNotFoundExciption("URL not found with ID: " + urlId));

        validateUrlOwnership(url, user);

        List<UrlAnalytics> allAnalytics = analyticsRepository.findByUrlOrderByClickedAtDesc(url);

        return UrlAnalyticsSummaryResponse.builder()
                .urlId(url.getId())
                .shortCode(url.getShortCode())
                .originalUrl(url.getOriginalUrl())
                .totalClicks(url.getClickCount())
                .clicksByCountry(convertToMap(analyticsRepository.countClicksByCountry(url)))
                .clicksByCity(convertToMap(analyticsRepository.countClicksByCity(url)))
                .clicksByDevice(convertToMap(analyticsRepository.countClicksByDevice(url)))
                .clicksByBrowser(convertToMap(analyticsRepository.countClicksByBrowser(url)))
                .clicksByOS(convertToMap(analyticsRepository.countClicksByOS(url)))
                .clicksByReferrer(convertToMap(analyticsRepository.countClicksByReferrer(url)))
                .clicksByDate(convertToMap(analyticsRepository.countClicksByDate(url)))
                .clicksByHour(getClicksByHour(allAnalytics))
                .recentClicks(getRecentClicks(url))
                .build();
    }

    /**
     * Extract IP address from request (handles proxies and load balancers)
     */
    private String extractIpAddress(HttpServletRequest request) {
        String[] headers = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.contains(",") ? ip.split(",")[0].trim() : ip;
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * Extract domain from URL
     */
    private String extractDomain(String url) {
        if (url == null || url.isEmpty()) {
            return Constants.Analytics.DIRECT_REFERRER;
        }

        try {
            String domain = url.replaceAll("^https?://", "");
            domain = domain.split("/")[0];
            domain = domain.replaceAll("^www\\.", "");
            return domain;
        } catch (Exception e) {
            log.warn("Failed to extract domain from URL: {}", url);
            return Constants.Analytics.UNKNOWN_VALUE;
        }
    }

    /**
     * Validate that the URL belongs to the user
     */
    private void validateUrlOwnership(Url url, User user) {
        if (!url.getUser().getId().equals(user.getId())) {
            throw new RecordNotFoundExciption("URL not found or you don't have access");
        }
    }

    /**
     * Convert repository query result to Map
     */
    private Map<String, Long> convertToMap(List<Object[]> results) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] result : results) {
            String key = result[0] != null ? result[0].toString() : Constants.Analytics.UNKNOWN_VALUE;
            Long value = result[1] != null ? ((Number) result[1]).longValue() : 0L;
            map.put(key, value);
        }
        return map;
    }

    /**
     * Group clicks by hour of day
     */
    private Map<String, Long> getClicksByHour(List<UrlAnalytics> analytics) {
        return analytics.stream()
                .collect(Collectors.groupingBy(
                        a -> String.format("%02d:00", a.getClickedAt().getHour()),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    /**
     * Get recent clicks (last 10)
     */
    private List<UrlAnalyticsResponse> getRecentClicks(Url url) {
        return analyticsRepository.findTop10ByUrlOrderByClickedAtDesc(url)
                .stream()
                .map(analyticsMapper::toResponse)
                .collect(Collectors.toList());
    }
}

