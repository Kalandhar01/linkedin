package com.linkedin.backend.service;

import com.linkedin.backend.dto.response.LikeResponse;
import com.linkedin.backend.dto.response.UserResponse;

import java.util.List;

public interface LikeService {

    LikeResponse toggleLike(Long postId, Long userId);

    long getLikesCount(Long postId);

    List<UserResponse> getLikedUsers(Long postId);
}
