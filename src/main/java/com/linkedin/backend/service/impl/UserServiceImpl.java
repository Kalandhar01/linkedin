package com.linkedin.backend.service.impl;

import com.linkedin.backend.dto.request.UpdateProfileRequest;
import com.linkedin.backend.dto.request.UserLoginRequest;
import com.linkedin.backend.dto.request.UserRegisterRequest;
import com.linkedin.backend.dto.response.UserResponse;
import com.linkedin.backend.entity.User;
import com.linkedin.backend.exception.ResourceNotFoundException;
import com.linkedin.backend.repository.UserRepository;
import com.linkedin.backend.service.UserService;
import com.linkedin.backend.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(Messages.EMAIL_ALREADY_EXISTS);
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .headline(request.getHeadline())
                .bio(request.getBio())
                .profileImage(request.getProfileImage())
                .build();

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse login(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(Messages.INVALID_CREDENTIALS));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException(Messages.INVALID_CREDENTIALS);
        }

        return UserResponse.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        return UserResponse.from(getUserEntityById(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getUserEntityById(userId);

        if (userRepository.existsByEmail(request.getEmail()) && !user.getEmail().equals(request.getEmail())) {
            throw new IllegalArgumentException(Messages.EMAIL_ALREADY_EXISTS);
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(request.getPassword());
        }
        user.setHeadline(request.getHeadline());
        user.setBio(request.getBio());
        user.setProfileImage(request.getProfileImage());

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(Messages.USER_NOT_FOUND + userId));
    }
}
