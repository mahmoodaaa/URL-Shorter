package com.example.URL_Shortener_Service.with.Analytics.controller;

import com.example.URL_Shortener_Service.with.Analytics.exception.RecordNotFoundExciption;
import com.example.URL_Shortener_Service.with.Analytics.exception.UrlExpiredException;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.service.IUrlAnalyticsService;
import com.example.URL_Shortener_Service.with.Analytics.service.IUrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "URL Redirect", description = "Public endpoint for short URL redirection")
public class RedirectController {

    private final IUrlService urlService;
    private final IUrlAnalyticsService analyticsService;

  
    @GetMapping("/{shortCode}")
    @Operation(
            summary = "Redirect to original URL", 
            description = "Public endpoint that redirects to the original URL and tracks analytics. No authentication required."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "302", description = "Redirect to original URL"),
            @ApiResponse(responseCode = "404", description = "Short URL not found or deactivated"),
            @ApiResponse(responseCode = "410", description = "Short URL has expired")
    })
    public ResponseEntity<Void> redirectToOriginalUrl(
            @Parameter(description = "Short code of the URL to redirect", required = true, example = "abc123")
            @PathVariable String shortCode,
            HttpServletRequest request
    ) {
        log.info("Redirect request received for short code: {}", shortCode);

        try {
            // Get URL by short code
            Url url = urlService.getUrlByShortCode(shortCode);

            // Check if URL is active
            if (!url.getIsActive()) {
                log.warn("Short URL is deactivated: {}", shortCode);
                throw new RecordNotFoundExciption("Short URL has been deactivated: " + shortCode);
            }

            // Check if URL is expired
            if (url.isExpired()) {
                log.warn("Short URL has expired: {}", shortCode);
                throw new UrlExpiredException(shortCode, "has expired");
            }

            // Track analytics (in a separate transaction - don't fail redirect if analytics fails)
            try {
                analyticsService.trackClick(url, request);
                urlService.incrementClickCount(url);
                log.debug("Analytics tracked successfully for: {}", shortCode);
            } catch (Exception e) {
                // Log error but don't fail the redirect
                log.error("Failed to track analytics for {}: {}", shortCode, e.getMessage(), e);
            }

            // Validate original URL
            String originalUrl = url.getOriginalUrl();
            if (originalUrl == null || originalUrl.trim().isEmpty()) {
                log.error("Original URL is null or empty for short code: {}", shortCode);
                throw new RecordNotFoundExciption("Invalid URL configuration for: " + shortCode);
            }

            // Ensure URL has protocol
            if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
                originalUrl = "https://" + originalUrl;
                log.debug("Added https:// protocol to URL: {}", originalUrl);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create(originalUrl));
            
            log.info("Redirecting {} to {}", shortCode, originalUrl);
            return new ResponseEntity<>(headers, HttpStatus.FOUND);

        } catch (RecordNotFoundExciption | UrlExpiredException e) {
            // Re-throw known exceptions (will be handled by GlobalExceptionHandler)
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error processing redirect for {}: {}", shortCode, e.getMessage(), e);
            throw new RuntimeException("Error processing redirect: " + e.getMessage(), e);
        }
    }
}

