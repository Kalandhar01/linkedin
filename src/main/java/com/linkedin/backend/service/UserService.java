package com.linkedin.backend.service;

import com.linkedin.backend.dto.request.UpdateProfileRequest;
import com.linkedin.backend.dto.request.UserLoginRequest;
import com.linkedin.backend.dto.request.UserRegisterRequest;
import com.linkedin.backend.dto.response.UserResponse;
import com.linkedin.backend.entity.User;

import java.util.List;

public interface UserService {

    UserResponse register(UserRegisterRequest request);

    UserResponse login(UserLoginRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    User getUserEntityById(Long userId);
}
