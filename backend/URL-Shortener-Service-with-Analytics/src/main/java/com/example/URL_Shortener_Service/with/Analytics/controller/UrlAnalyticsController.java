package com.example.URL_Shortener_Service.with.Analytics.controller;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.ApiResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlAnalyticsSummaryResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.service.IAuthService;
import com.example.URL_Shortener_Service.with.Analytics.service.IUrlAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/analytics")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "URL Analytics", description = "Endpoints for viewing URL analytics and statistics")
public class UrlAnalyticsController extends BaseController {

    private final IUrlAnalyticsService analyticsService;

    public UrlAnalyticsController(IAuthService authService, IUrlAnalyticsService analyticsService) {
        super(authService);
        this.analyticsService = analyticsService;
    }

    /**
     * Get analytics summary for a specific URL
     */
    @GetMapping("/urls/{urlId}")
    @Operation(
            summary = "Get URL analytics",
            description = "Retrieve comprehensive analytics including clicks, geographic data, device info, and traffic sources"
    )
    public ResponseEntity<ApiResponse<UrlAnalyticsSummaryResponse>> getUrlAnalytics(
            @Parameter(description = "URL ID", required = true)
            @PathVariable Long urlId,
            Authentication authentication
    ) {
        User user = getCurrentUser(authentication);
        UrlAnalyticsSummaryResponse response = analyticsService.getAnalyticsSummary(urlId, user);
        return success(response);
    }
}

