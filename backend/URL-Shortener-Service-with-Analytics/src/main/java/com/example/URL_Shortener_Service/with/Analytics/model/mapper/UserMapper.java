package com.example.URL_Shortener_Service.with.Analytics.model.mapper;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RegisterRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.model.enums.UserRole;
import org.springframework.stereotype.Component;


@Component
public class UserMapper {

    public User toEntity(RegisterRequest request, String encodedPassword) {
        if (request == null) {
            return null;
        }

        return User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(encodedPassword)
                .role(UserRole.USER)
                .isActive(true)
                .build();
    }

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

