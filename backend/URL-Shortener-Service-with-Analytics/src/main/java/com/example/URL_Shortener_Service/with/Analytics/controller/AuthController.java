package com.example.URL_Shortener_Service.with.Analytics.controller;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.LoginRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RefreshTokenRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RegisterRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.ApiResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.AuthResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.RefreshTokenResponse;
import com.example.URL_Shortener_Service.with.Analytics.service.IAuthService;
import com.example.URL_Shortener_Service.with.Analytics.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController extends BaseController {

    private final IAuthService authService;

    public AuthController(IAuthService authService) {
        super(authService);
        this.authService = authService;
    }

    /**
     * Register a new user or admin
     * If adminSecretKey is provided and valid, user will be registered as ADMIN
     * Otherwise, user will be registered as regular USER
     */
    @PostMapping("/register")
    @Operation(
            summary = "Register new user", 
            description = "Create a new user account. Optionally provide adminSecretKey to register as ADMIN"
    )
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return created(Constants.Messages.USER_REGISTERED, response);
    }

    /**
     * Login existing user
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and get JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return success(Constants.Messages.LOGIN_SUCCESS, response);
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Get new access token using refresh token")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        RefreshTokenResponse response = authService.refreshToken(request);
        return success("Token refreshed successfully", response);
    }


    @PostMapping("/logout")
    @Operation(
            summary = "Logout",
            description = "Logout user (client should remove tokens). Since tokens are stateless, this is informational."
    )
    public ResponseEntity<ApiResponse<String>> logout() {
        return success("Logged out successfully. Please remove tokens from client.");
    }
}

