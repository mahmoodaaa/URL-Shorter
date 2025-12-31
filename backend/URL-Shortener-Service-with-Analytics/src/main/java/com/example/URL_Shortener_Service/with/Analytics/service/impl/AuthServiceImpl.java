package com.example.URL_Shortener_Service.with.Analytics.service.impl;

import com.example.URL_Shortener_Service.with.Analytics.config.JwtProvider;
import com.example.URL_Shortener_Service.with.Analytics.exception.ConflictException;
import com.example.URL_Shortener_Service.with.Analytics.exception.UnauthorizedException;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.LoginRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RefreshTokenRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RegisterRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.AuthResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.RefreshTokenResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import com.example.URL_Shortener_Service.with.Analytics.model.mapper.UserMapper;
import com.example.URL_Shortener_Service.with.Analytics.repository.UserRepository;
import com.example.URL_Shortener_Service.with.Analytics.service.IAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Value("${jwt.expiration:86400000}") // 24 hours default
    private Long accessTokenExpirationMs;

    @Value("${admin.secret.key}")
    private String adminSecretKey;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered: " + request.getEmail());
        }

        // Determine user role based on adminSecretKey
        boolean isAdmin = false;
        if (request.getAdminSecretKey() != null && !request.getAdminSecretKey().isEmpty()) {
            if (adminSecretKey.equals(request.getAdminSecretKey())) {
                isAdmin = true;
                log.info("Admin secret key validated. Registering as ADMIN");
            } else {
                throw new UnauthorizedException("Invalid admin secret key");
            }
        }

        // Create user entity using mapper
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = userMapper.toEntity(request, encodedPassword);
        
        // Override role if admin
        if (isAdmin) {
            user.setRole(com.example.URL_Shortener_Service.with.Analytics.model.enums.UserRole.ADMIN);
        }

        user = userRepository.save(user);
        log.info("User registered successfully: {} with role: {}", user.getEmail(), user.getRole());

        // Create authentication object
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );

        // Generate access token
        String accessToken = jwtProvider.generateToken(authentication);

        // Generate refresh token (longer expiration, same JWT structure)
        String refreshToken = jwtProvider.generateRefreshToken(authentication);

        // Build response
        UserResponse userResponse = userMapper.toResponse(user);
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000) // Convert to seconds
                .user(userResponse)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("User attempting to login with email: {}", request.getEmail());

        // Check if user exists
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.error("Login failed: User not found with email: {}", request.getEmail());
                    return new UnauthorizedException("Invalid email or password");
                });


        if (!user.getIsActive()) {
            log.error("Login failed: User account is deactivated: {}", request.getEmail());
            throw new UnauthorizedException("Account is deactivated. Please contact support.");
        }

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Generate access token
            String accessToken = jwtProvider.generateToken(authentication);

            // Generate refresh token
            String refreshToken = jwtProvider.generateRefreshToken(authentication);

            UserResponse userResponse = userMapper.toResponse(user);

            log.info("User logged in successfully: {}", user.getEmail());
            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(accessTokenExpirationMs / 1000)
                    .user(userResponse)
                    .build();

        } catch (org.springframework.security.core.AuthenticationException e) {
            log.error("Login failed for email {}: Bad credentials (wrong password)", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        } catch (Exception e) {
            log.error("Login failed for email {}: {}", request.getEmail(), e.getMessage(), e);
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    @Override
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing access token");

        try {
            // Verify refresh token
            String refreshToken = request.getRefreshToken();
            String email = jwtProvider.getEmailFromJwtToken(refreshToken);

            // Check if token is expired
            if (jwtProvider.isTokenExpired(refreshToken)) {
                throw new UnauthorizedException("Refresh token has expired. Please login again.");
            }

            // Get user
            User user = getUserByEmail(email);

            // Create authentication object
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user.getEmail(),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
            );

            // Generate new access token
            String newAccessToken = jwtProvider.generateToken(authentication);

            // Generate new refresh token
            String newRefreshToken = jwtProvider.generateRefreshToken(authentication);

            log.info("Tokens refreshed successfully for user: {}", email);

            return RefreshTokenResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(accessTokenExpirationMs / 1000)
                    .build();

        } catch (Exception e) {
            log.error("Token refresh failed: {}", e.getMessage());
            throw new UnauthorizedException("Invalid or expired refresh token");
        }
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found with email: " + email));
    }
}

