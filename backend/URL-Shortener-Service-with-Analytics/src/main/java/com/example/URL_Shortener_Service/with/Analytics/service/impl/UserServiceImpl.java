package com.example.URL_Shortener_Service.with.Analytics.service.impl;

import com.example.URL_Shortener_Service.with.Analytics.exception.BadRequestException;
import com.example.URL_Shortener_Service.with.Analytics.exception.RecordNotFoundExciption;
import com.example.URL_Shortener_Service.with.Analytics.exception.UnauthorizedException;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.ChangePasswordRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.UpdateUserRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserProfileResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserStatsResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.model.mapper.UserMapper;
import com.example.URL_Shortener_Service.with.Analytics.repository.UrlRepository;
import com.example.URL_Shortener_Service.with.Analytics.repository.UserRepository;
import com.example.URL_Shortener_Service.with.Analytics.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(User user) {
        log.debug("Fetching profile for user: {}", user.getEmail());

        UserResponse userResponse = userMapper.toResponse(user);
        UserStatsResponse stats = getUserStats(user);

        return UserProfileResponse.builder()
                .user(userResponse)
                .stats(stats)
                .build();
    }

    // ========== User Profile Methods ==========

    @Override
    @Transactional
    public UserResponse updateUserProfile(User user, UpdateUserRequest request) {
        log.info("Updating profile for user: {}", user.getEmail());

        // Update full name if provided
        if (request.getFullName() != null && !request.getFullName().isEmpty()) {
            user.setFullName(request.getFullName());
        }

        // Update password if provided
        if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
            if (request.getCurrentPassword() == null || request.getCurrentPassword().isEmpty()) {
                throw new BadRequestException("Current password is required to change password");
            }

            // Verify current password
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new UnauthorizedException("Current password is incorrect");
            }

            // Set new password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            log.info("Password updated for user: {}", user.getEmail());
        }

        user = userRepository.save(user);
        log.info("Profile updated successfully for user: {}", user.getEmail());

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", user.getEmail());

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect");
        }

        // Verify new password matches confirmation
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }

        // Verify new password is different from current
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new BadRequestException("New password must be different from current password");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void deactivateAccount(User user) {
        log.info("Deactivating account (soft delete) for user: {}", user.getEmail());

        user.setIsActive(false);
        userRepository.save(user);

        log.info("Account deactivated successfully for user: {}", user.getEmail());
    }

    // ========== Admin Methods ==========

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.debug("Admin: Fetching all users");
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        log.debug("Admin: Fetching user by ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundExciption("User not found with ID: " + userId));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void toggleUserActivation(Long userId, Boolean isActive) {
        log.info("Admin: Toggling user activation for ID: {} to: {}", userId, isActive);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundExciption("User not found with ID: " + userId));

        user.setIsActive(isActive);
        userRepository.save(user);

        log.info("Admin: User {} activation toggled to: {}", user.getEmail(), isActive);
    }

    // ========== Private Helper Methods ==========

    /**
     * Calculate user statistics
     */
    private UserStatsResponse getUserStats(User user) {
        log.debug("Calculating statistics for user: {}", user.getEmail());

        List<Url> userUrls = urlRepository.findByUserOrderByCreatedAtDesc(user);

        long totalUrls = userUrls.size();
        long activeUrls = userUrls.stream().filter(Url::getIsActive).count();
        long inactiveUrls = totalUrls - activeUrls;
        long totalClicks = userUrls.stream().mapToLong(Url::getClickCount).sum();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.minusWeeks(1);
        LocalDateTime startOfMonth = now.minusMonths(1);

        long urlsCreatedToday = userUrls.stream()
                .filter(url -> url.getCreatedAt().isAfter(startOfDay))
                .count();

        long urlsCreatedThisWeek = userUrls.stream()
                .filter(url -> url.getCreatedAt().isAfter(startOfWeek))
                .count();

        long urlsCreatedThisMonth = userUrls.stream()
                .filter(url -> url.getCreatedAt().isAfter(startOfMonth))
                .count();

        return UserStatsResponse.builder()
                .totalUrls(totalUrls)
                .activeUrls(activeUrls)
                .inactiveUrls(inactiveUrls)
                .totalClicks(totalClicks)
                .urlsCreatedToday(urlsCreatedToday)
                .urlsCreatedThisWeek(urlsCreatedThisWeek)
                .urlsCreatedThisMonth(urlsCreatedThisMonth)
                .build();
    }
}

