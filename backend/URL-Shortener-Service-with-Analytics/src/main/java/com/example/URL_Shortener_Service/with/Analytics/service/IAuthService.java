package com.example.URL_Shortener_Service.with.Analytics.service;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.LoginRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RefreshTokenRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.RegisterRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.AuthResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.RefreshTokenResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;

public interface IAuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    RefreshTokenResponse refreshToken(RefreshTokenRequest request);

    User getUserByEmail(String email);
}
