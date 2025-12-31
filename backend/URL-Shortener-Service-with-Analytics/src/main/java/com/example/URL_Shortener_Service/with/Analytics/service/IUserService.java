package com.example.URL_Shortener_Service.with.Analytics.service;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.ChangePasswordRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.UpdateUserRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserProfileResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UserResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;

import java.util.List;


public interface IUserService {


    UserProfileResponse getCurrentUserProfile(User user);

    UserResponse updateUserProfile(User user, UpdateUserRequest request);

    void changePassword(User user, ChangePasswordRequest request);

    void deactivateAccount(User user);

    // ========== Admin Methods ==========

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long userId);

    void toggleUserActivation(Long userId, Boolean isActive);
}

