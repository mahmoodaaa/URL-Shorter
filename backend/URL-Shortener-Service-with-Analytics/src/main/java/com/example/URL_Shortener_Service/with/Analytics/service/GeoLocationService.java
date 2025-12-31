package com.example.URL_Shortener_Service.with.Analytics.service;

import com.example.URL_Shortener_Service.with.Analytics.util.Constants;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import com.maxmind.geoip2.record.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.net.InetAddress;

/**
 * Service for detecting geographic location from IP address using GeoIP2
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GeoLocationService {

    @Value("${geoip.database.path}")
    private String databasePath;

    @Value("${geoip.use-external-api:true}")
    private boolean useExternalApi;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    private DatabaseReader databaseReader;

    /**
     * Initialize GeoIP2 database reader
     */
    @PostConstruct
    public void init() {
        try {
            File database = new File(databasePath);
            if (!database.exists()) {
                log.warn("GeoIP database not found at: {}. Geographic location detection will be disabled.", databasePath);
                return;
            }
            databaseReader = new DatabaseReader.Builder(database).build();
            log.info("GeoIP database loaded successfully from: {}", databasePath);
        } catch (Exception e) {
            log.error("Failed to load GeoIP database: {}", e.getMessage());
        }
    }

    /**
     * Get geographic location data from IP address
     * Tries GeoIP2 database first, then falls back to external API if needed
     */
    public LocationData getLocation(String ipAddress) {
        if (ipAddress == null || ipAddress.isEmpty()) {
            log.warn("IP address is null or empty");
            return createUnknownLocation();
        }

        // Normalize IPv6 localhost
        if (ipAddress.equals("0:0:0:0:0:0:0:1")) {
            ipAddress = "127.0.0.1";
        }

        log.info("Getting location for IP: {}", ipAddress);

        // Check if it's a private IP
        boolean isPrivate = isPrivateIP(ipAddress);
        if (isPrivate) {
            log.info("Private IP detected: {}. Will try external API if enabled.", ipAddress);
        }

        // Try GeoIP2 database first (works for public IPs only)
        LocationData location = null;
        if (!isPrivate) {
            location = tryGeoIP2Database(ipAddress);
            if (location != null && !isUnknownLocation(location)) {
                log.info("Location found using GeoIP2 database for IP {}: {}, {}", 
                        ipAddress, location.getCountry(), location.getCity());
                return location;
            }
        }

        // For private IPs or if GeoIP2 failed, try external API
        if (isPrivate || isUnknownLocation(location)) {
            if (useExternalApi) {
                log.info("Trying external API (ip-api.com) for IP: {}", ipAddress);
                LocationData externalLocation = tryExternalAPI(ipAddress);
                if (externalLocation != null && !isUnknownLocation(externalLocation)) {
                    log.info("Location found using external API for IP {}: {}, {}", 
                            ipAddress, externalLocation.getCountry(), externalLocation.getCity());
                    return externalLocation;
                } else {
                    log.warn("External API could not determine location for private IP: {}. " +
                            "This is expected for local network IPs (192.168.x.x, 10.x.x.x). " +
                            "To get real location, use ngrok or access from a public network.", ipAddress);
                }
            } else {
                log.warn("External API is disabled. Cannot determine location for private IP: {}", ipAddress);
            }
            
            // If still unknown and it's localhost, return Local
            if (ipAddress.equals("127.0.0.1") || ipAddress.equals("localhost")) {
                log.info("Localhost IP detected: {}. Returning Local location.", ipAddress);
                return LocationData.builder()
                        .country(Constants.Analytics.LOCAL_LOCATION)
                        .city(Constants.Analytics.LOCAL_LOCATION)
                        .region(Constants.Analytics.LOCAL_LOCATION)
                        .build();
            }
            
            // For other private IPs, return Local as well
            if (isPrivate) {
                log.info("Private IP {} detected. Returning Local location.", ipAddress);
                return LocationData.builder()
                        .country(Constants.Analytics.LOCAL_LOCATION)
                        .city(Constants.Analytics.LOCAL_LOCATION)
                        .region(Constants.Analytics.LOCAL_LOCATION)
                        .build();
            }
        }

        // Fallback to unknown
        log.warn("Could not determine location for IP: {}", ipAddress);
        return createUnknownLocation();
    }

    /**
     * Try to get location using GeoIP2 database
     */
    private LocationData tryGeoIP2Database(String ipAddress) {
        if (databaseReader == null) {
            log.debug("GeoIP database not initialized");
            return null;
        }

        try {
            InetAddress inetAddress = InetAddress.getByName(ipAddress);
            CityResponse response = databaseReader.city(inetAddress);

            Country country = response.getCountry();
            City city = response.getCity();
            Subdivision subdivision = response.getMostSpecificSubdivision();
            Location location = response.getLocation();

            return LocationData.builder()
                    .country(country.getName() != null ? country.getName() : Constants.Analytics.UNKNOWN_VALUE)
                    .city(city.getName() != null ? city.getName() : Constants.Analytics.UNKNOWN_VALUE)
                    .region(subdivision.getName() != null ? subdivision.getName() : Constants.Analytics.UNKNOWN_VALUE)
                    .latitude(location.getLatitude())
                    .longitude(location.getLongitude())
                    .build();

        } catch (Exception e) {
            log.debug("GeoIP2 database lookup failed for IP {}: {}", ipAddress, e.getMessage());
            return null;
        }
    }

    /**
     * Try to get location using external API (ip-api.com - free tier)
     * Note: This API cannot determine location for private IPs (192.168.x.x, 10.x.x.x, etc.)
     * For private IPs, it will return "fail" status
     * Also detects VPN/Proxy usage
     */
    private LocationData tryExternalAPI(String ipAddress) {
        try {
            // Using ip-api.com free tier (no API key required, 45 requests/minute)
            // Added 'proxy' and 'hosting' fields to detect VPN/Proxy
            String url = "http://ip-api.com/json/" + ipAddress + "?fields=status,message,country,city,regionName,lat,lon,proxy,hosting";
            
            log.debug("Calling external API: {}", url);
            String response = restTemplate.getForObject(url, String.class);
            if (response == null) {
                log.warn("External API returned null response for IP: {}", ipAddress);
                return null;
            }

            log.debug("External API response: {}", response);
            JsonNode jsonNode = objectMapper.readTree(response);
            
            // Check if request was successful
            String status = jsonNode.has("status") ? jsonNode.get("status").asText() : "fail";
            if (!"success".equals(status)) {
                String message = jsonNode.has("message") ? jsonNode.get("message").asText() : "Unknown error";
                log.warn("External API returned error for IP {}: {} - {}", ipAddress, status, message);
                
                // If it's a private IP, this is expected
                if (isPrivateIP(ipAddress)) {
                    log.info("Private IP {} cannot be geolocated by external API. " +
                            "This is expected behavior. Use ngrok or access from public network for real location.", ipAddress);
                }
                return null;
            }

            String country = jsonNode.has("country") && !jsonNode.get("country").isNull() 
                    ? jsonNode.get("country").asText() 
                    : Constants.Analytics.UNKNOWN_VALUE;
            
            String city = jsonNode.has("city") && !jsonNode.get("city").isNull() 
                    ? jsonNode.get("city").asText() 
                    : Constants.Analytics.UNKNOWN_VALUE;
            
            String region = jsonNode.has("regionName") && !jsonNode.get("regionName").isNull() 
                    ? jsonNode.get("regionName").asText() 
                    : Constants.Analytics.UNKNOWN_VALUE;

            Double latitude = jsonNode.has("lat") && !jsonNode.get("lat").isNull() 
                    ? jsonNode.get("lat").asDouble() 
                    : null;
            
            Double longitude = jsonNode.has("lon") && !jsonNode.get("lon").isNull() 
                    ? jsonNode.get("lon").asDouble() 
                    : null;

            // Detect VPN/Proxy
            boolean isProxy = jsonNode.has("proxy") && jsonNode.get("proxy").asBoolean();
            boolean isHosting = jsonNode.has("hosting") && jsonNode.get("hosting").asBoolean();
            boolean isVpnOrProxy = isProxy || isHosting;

            if (isVpnOrProxy) {
                log.warn("VPN/Proxy detected for IP {}: proxy={}, hosting={}. " +
                        "Location may not reflect user's actual location.", ipAddress, isProxy, isHosting);
            }

            log.info("External API successfully returned location for IP {}: Country={}, City={}, Region={}, VPN/Proxy={}", 
                    ipAddress, country, city, region, isVpnOrProxy);

            return LocationData.builder()
                    .country(country)
                    .city(city)
                    .region(region)
                    .latitude(latitude)
                    .longitude(longitude)
                    .isVpnOrProxy(isVpnOrProxy)
                    .build();

        } catch (Exception e) {
            log.error("External API lookup failed for IP {}: {}", ipAddress, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Check if IP is private/local
     */
    private boolean isPrivateIP(String ipAddress) {
        return ipAddress.startsWith("192.168.") ||
               ipAddress.startsWith("10.") ||
               (ipAddress.startsWith("172.") && isPrivate172Range(ipAddress)) ||
               ipAddress.equals("127.0.0.1");
    }


    private boolean isPrivate172Range(String ipAddress) {
        try {
            String[] parts = ipAddress.split("\\.");
            if (parts.length >= 2) {
                int secondOctet = Integer.parseInt(parts[1]);
                return secondOctet >= 16 && secondOctet <= 31;
            }
        } catch (Exception e) {
            // Ignore
        }
        return false;
    }


    private boolean isUnknownLocation(LocationData location) {
        if (location == null) return true;
        return Constants.Analytics.UNKNOWN_VALUE.equals(location.getCountry()) &&
               Constants.Analytics.UNKNOWN_VALUE.equals(location.getCity());
    }

    private LocationData createUnknownLocation() {
        return LocationData.builder()
                .country(Constants.Analytics.UNKNOWN_VALUE)
                .city(Constants.Analytics.UNKNOWN_VALUE)
                .region(Constants.Analytics.UNKNOWN_VALUE)
                .build();
    }

    /**
     * Data class to hold location information
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class LocationData {
        private String country;
        private String city;
        private String region;
        private Double latitude;
        private Double longitude;
        
        @lombok.Builder.Default
        private Boolean isVpnOrProxy = false;  // VPN/Proxy detection flag
    }
}

