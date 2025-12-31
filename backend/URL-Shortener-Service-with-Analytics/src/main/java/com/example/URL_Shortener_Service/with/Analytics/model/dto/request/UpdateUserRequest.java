package com.example.URL_Shortener_Service.with.Analytics.model.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRequest {

    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String currentPassword; // Required to change password

    @Size(min = 6, max = 100, message = "New password must be at least 6 characters")
    private String newPassword;
}

