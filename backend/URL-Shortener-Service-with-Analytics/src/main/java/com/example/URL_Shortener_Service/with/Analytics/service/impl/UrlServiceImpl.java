package com.example.URL_Shortener_Service.with.Analytics.service.impl;

import com.example.URL_Shortener_Service.with.Analytics.exception.ConflictException;
import com.example.URL_Shortener_Service.with.Analytics.exception.RecordNotFoundExciption;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.CreateUrlRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.model.mapper.UrlMapper;
import com.example.URL_Shortener_Service.with.Analytics.repository.UrlRepository;
import com.example.URL_Shortener_Service.with.Analytics.service.IUrlService;
import com.example.URL_Shortener_Service.with.Analytics.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of URL shortening service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UrlServiceImpl implements IUrlService {

    private final UrlRepository urlRepository;
    private final UrlMapper urlMapper;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request, User user) {
        log.info("Creating short URL for user: {} with original URL: {}", user.getEmail(), request.getOriginalUrl());

        String shortCode = determineShortCode(request);
        LocalDateTime expiresAt = calculateExpirationDate(request);

        // Use mapper to create URL entity
        Url url = urlMapper.toEntity(request, shortCode, user, expiresAt);

        url = urlRepository.save(url);
        log.info("Short URL created successfully: {} -> {}", url.getShortCode(), url.getOriginalUrl());

        return urlMapper.toResponse(url);
    }

    @Override
    @Transactional(readOnly = true)
    public Url getUrlByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RecordNotFoundExciption("Short URL not found: " + shortCode));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UrlResponse> getUserUrls(User user) {
        log.debug("Fetching all URLs for user: {}", user.getEmail());
        List<Url> urls = urlRepository.findByUserOrderByCreatedAtDesc(user);
        return urls.stream()
                .map(urlMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UrlResponse getUrlById(Long urlId, User user) {
        log.debug("Fetching URL with ID: {} for user: {}", urlId, user.getEmail());
        Url url = urlRepository.findById(urlId)
                .orElseThrow(() -> new RecordNotFoundExciption("URL not found with ID: " + urlId));

        validateUrlOwnership(url, user);
        return urlMapper.toResponse(url);
    }

    @Override
    @Transactional
    public void deleteUrl(Long urlId, User user) {
        log.info("Attempting to delete URL with ID: {} for user: {}", urlId, user.getEmail());
        Url url = urlRepository.findById(urlId)
                .orElseThrow(() -> new RecordNotFoundExciption("URL not found with ID: " + urlId));

        validateUrlOwnership(url, user);

        url.setIsActive(false);
        urlRepository.save(url);
        
        log.info("URL deactivated successfully: {}", url.getShortCode());
    }

    @Override
    @Transactional
    public void incrementClickCount(Url url) {
        url.incrementClickCount();
        urlRepository.save(url);
    }

    /**
     * Determine short code based on request (custom alias or generated)
     */
    private String determineShortCode(CreateUrlRequest request) {
        if (request.getCustomAlias() != null && !request.getCustomAlias().isEmpty()) {
            validateCustomAlias(request.getCustomAlias());
            return request.getCustomAlias();
        }
        return generateUniqueShortCode();
    }

    /**
     * Validate custom alias availability
     */
    private void validateCustomAlias(String customAlias) {
        if (urlRepository.existsByCustomAlias(customAlias)) {
            throw new ConflictException("Custom alias already exists: " + customAlias);
        }
    }

    /**
     * Calculate expiration date if provided
     */
    private LocalDateTime calculateExpirationDate(CreateUrlRequest request) {
        if (request.getExpirationDays() != null && request.getExpirationDays() > 0) {
            return LocalDateTime.now().plusDays(request.getExpirationDays());
        }
        return null;
    }

    /**
     * Validate that the URL belongs to the user
     */
    private void validateUrlOwnership(Url url, User user) {
        if (!url.getUser().getId().equals(user.getId())) {
            throw new RecordNotFoundExciption("URL not found or you don't have access");
        }
    }

    /**
     * Generate a unique random short code
     */
    private String generateUniqueShortCode() {
        for (int attempt = 1; attempt <= Constants.UrlGeneration.MAX_GENERATION_ATTEMPTS; attempt++) {
            String shortCode = generateRandomString(Constants.UrlGeneration.SHORT_CODE_LENGTH);
            if (!urlRepository.existsByShortCode(shortCode)) {
                return shortCode;
            }
            log.debug("Short code collision on attempt {}: {}", attempt, shortCode);
        }
        
        throw new RuntimeException("Failed to generate unique short code after " 
                + Constants.UrlGeneration.MAX_GENERATION_ATTEMPTS + " attempts");
    }

    /**
     * Generate random alphanumeric string
     */
    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(Constants.UrlGeneration.CHARACTERS.charAt(
                    RANDOM.nextInt(Constants.UrlGeneration.CHARACTERS.length())));
        }
        return sb.toString();
    }
}

