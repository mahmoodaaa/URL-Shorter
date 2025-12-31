package com.example.URL_Shortener_Service.with.Analytics.model.mapper;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.CreateUrlRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
public class UrlMapper {

    private final UserMapper userMapper;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;


    public Url toEntity(CreateUrlRequest request, String shortCode, User user, LocalDateTime expiresAt) {
        if (request == null) {
            return null;
        }

        return Url.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(shortCode)
                .customAlias(request.getCustomAlias())
                .title(request.getTitle())
                .user(user)
                .clickCount(0L)
                .isActive(true)
                .expiresAt(expiresAt)
                .build();
    }

    public UrlResponse toResponse(Url url) {
        if (url == null) {
            return null;
        }

        return UrlResponse.builder()
                .id(url.getId())
                .originalUrl(url.getOriginalUrl())
                .shortCode(url.getShortCode())
                .shortUrl(baseUrl + "/" + url.getShortCode())
                .customAlias(url.getCustomAlias())
                .title(url.getTitle())
                .clickCount(url.getClickCount())
                .isActive(url.getIsActive())
                .isExpired(url.isExpired())
                .expiresAt(url.getExpiresAt())
                .createdAt(url.getCreatedAt())
                .owner(userMapper.toResponse(url.getUser()))
                .build();
    }
}

