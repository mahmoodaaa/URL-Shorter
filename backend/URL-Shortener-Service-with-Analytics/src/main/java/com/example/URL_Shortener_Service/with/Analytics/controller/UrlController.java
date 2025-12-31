package com.example.URL_Shortener_Service.with.Analytics.controller;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.CreateUrlRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.ApiResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.service.IAuthService;
import com.example.URL_Shortener_Service.with.Analytics.service.IUrlService;
import com.example.URL_Shortener_Service.with.Analytics.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/urls")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "URL Management", description = "Endpoints for creating and managing shortened URLs")
public class UrlController extends BaseController {

    private final IUrlService urlService;

    public UrlController(IAuthService authService, IUrlService urlService) {
        super(authService);
        this.urlService = urlService;
    }

    /**
     * Create a new shortened URL
     */
    @PostMapping
    @Operation(
            summary = "Create short URL",
            description = "Create a new shortened URL with optional custom alias and expiration"
    )
    public ResponseEntity<ApiResponse<UrlResponse>> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request,
            Authentication authentication
    ) {
        User user = getCurrentUser(authentication);
        UrlResponse response = urlService.createShortUrl(request, user);
        return created(Constants.Messages.URL_CREATED, response);
    }

    @GetMapping
    @Operation(
            summary = "Get user URLs",
            description = "Retrieve all shortened URLs created by the authenticated user"
    )
    public ResponseEntity<ApiResponse<List<UrlResponse>>> getUserUrls(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<UrlResponse> urls = urlService.getUserUrls(user);
        return success(urls);
    }


    @GetMapping("/{urlId}")
    @Operation(
            summary = "Get URL by ID",
            description = "Retrieve detailed information about a specific shortened URL"
    )
    public ResponseEntity<ApiResponse<UrlResponse>> getUrlById(
            @Parameter(description = "URL ID", required = true)
            @PathVariable Long urlId,
            Authentication authentication
    ) {
        User user = getCurrentUser(authentication);
        UrlResponse response = urlService.getUrlById(urlId, user);
        return success(response);
    }


    @DeleteMapping("/{urlId}")
    @Operation(
            summary = "Delete URL",
            description = "Deactivate a shortened URL (soft delete)"
    )
    public ResponseEntity<Void> deleteUrl(
            @Parameter(description = "URL ID", required = true)
            @PathVariable Long urlId,
            Authentication authentication
    ) {
        User user = getCurrentUser(authentication);
        urlService.deleteUrl(urlId, user);
        return noContent();
    }
}

