package com.example.URL_Shortener_Service.with.Analytics.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserAgentParserService {


    public DeviceInfo parseUserAgent(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return DeviceInfo.builder()
                    .deviceType("Unknown")
                    .browser("Unknown")
                    .operatingSystem("Unknown")
                    .build();
        }

        String deviceType = detectDeviceType(userAgent);
        String browser = detectBrowser(userAgent);
        String os = detectOperatingSystem(userAgent);

        return DeviceInfo.builder()
                .deviceType(deviceType)
                .browser(browser)
                .operatingSystem(os)
                .build();
    }

    private String detectDeviceType(String userAgent) {
        String ua = userAgent.toLowerCase();

        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone") || ua.contains("ipod")) {
            return "MOBILE";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            return "TABLET";
        } else {
            return "DESKTOP";
        }
    }

    private String detectBrowser(String userAgent) {
        String ua = userAgent.toLowerCase();

        if (ua.contains("edg")) {
            return "Edge";
        } else if (ua.contains("chrome")) {
            return "Chrome";
        } else if (ua.contains("firefox")) {
            return "Firefox";
        } else if (ua.contains("safari") && !ua.contains("chrome")) {
            return "Safari";
        } else if (ua.contains("opera") || ua.contains("opr")) {
            return "Opera";
        } else if (ua.contains("msie") || ua.contains("trident")) {
            return "Internet Explorer";
        } else {
            return "Unknown";
        }
    }

    private String detectOperatingSystem(String userAgent) {
        String ua = userAgent.toLowerCase();

        if (ua.contains("windows")) {
            return "Windows";
        } else if (ua.contains("mac os") || ua.contains("macos")) {
            return "MacOS";
        } else if (ua.contains("linux")) {
            return "Linux";
        } else if (ua.contains("android")) {
            return "Android";
        } else if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ipod")) {
            return "iOS";
        } else {
            return "Unknown";
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DeviceInfo {
        private String deviceType;
        private String browser;
        private String operatingSystem;
    }
}

