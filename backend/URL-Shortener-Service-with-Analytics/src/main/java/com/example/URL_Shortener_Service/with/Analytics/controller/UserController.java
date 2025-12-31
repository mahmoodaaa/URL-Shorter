package com.example.URL_Shortener_Service.with.Analytics.controller;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.ChangePasswordRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.UpdateUserRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.ApiResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserProfileResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.service.IAuthService;
import com.example.URL_Shortener_Service.with.Analytics.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "Endpoints for managing user accounts and profiles")
public class UserController extends BaseController {

    private final IUserService userService;

    public UserController(IAuthService authService, IUserService userService) {
        super(authService);
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get current user profile",
            description = "Retrieve authenticated user's profile with statistics"
    )
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile(Authentication authentication) {
        User user = getCurrentUser(authentication);
        UserProfileResponse profile = userService.getCurrentUserProfile(user);
        return success(profile);
    }


    /**
     * Update current user profile
     */
    @PutMapping("/me")
    @Operation(
            summary = "Update user profile",
            description = "Update authenticated user's profile information"
    )
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication
    ) {
        User user = getCurrentUser(authentication);
        UserResponse response = userService.updateUserProfile(user, request);
        return success("Profile updated successfully", response);
    }

    @PutMapping("/me/password")
    @Operation(
            summary = "Change password",
            description = "Change user's password"
    )
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        User user = getCurrentUser(authentication);
        userService.changePassword(user, request);
        return success("Password changed successfully");
    }

    /**
     * Deactivate current user account (soft delete)
     */
    @DeleteMapping("/me")
    @Operation(
            summary = "Deactivate account",
            description = "Deactivate your account (soft delete). Contact admin to reactivate."
    )
    public ResponseEntity<ApiResponse<String>> deactivateAccount(Authentication authentication) {
        User user = getCurrentUser(authentication);
        userService.deactivateAccount(user);
        return success("Account deactivated successfully. Contact admin to reactivate.");
    }

    // ========== Admin Endpoints ==========

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get all users",
            description = "Retrieve all users in the system (Admin only)"
    )
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return success(users);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get user by ID",
            description = "Retrieve specific user by ID (Admin only)"
    )
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId
    ) {
        UserResponse user = userService.getUserById(userId);
        return success(user);
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Toggle user status",
            description = "Activate or deactivate user account (Admin only). This is a soft delete.")

    public ResponseEntity<ApiResponse<String>> toggleUserActivation(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "Activation status (true=active, false=deactivated)", required = true)
            @RequestParam Boolean isActive
    ) {
        userService.toggleUserActivation(userId, isActive);
        String message = isActive 
            ? "User account activated successfully" 
            : "User account deactivated successfully (soft delete)";
        return success(message);
    }
}

