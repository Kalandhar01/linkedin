package com.linkedin.backend.service.impl;

import com.linkedin.backend.dto.response.LikeResponse;
import com.linkedin.backend.dto.response.UserResponse;
import com.linkedin.backend.entity.Post;
import com.linkedin.backend.entity.PostLike;
import com.linkedin.backend.entity.User;
import com.linkedin.backend.exception.ResourceNotFoundException;
import com.linkedin.backend.repository.PostLikeRepository;
import com.linkedin.backend.repository.PostRepository;
import com.linkedin.backend.service.LikeService;
import com.linkedin.backend.service.UserService;
import com.linkedin.backend.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final UserService userService;

    @Override
    @Transactional
    public LikeResponse toggleLike(Long postId, Long userId) {
        Post post = getPostEntityById(postId);
        User user = userService.getUserEntityById(userId);

        boolean nowLiked;
        postLikeRepository.findByPostIdAndUserId(postId, userId)
                .ifPresentOrElse(
                        postLikeRepository::delete,
                        () -> postLikeRepository.save(PostLike.builder()
                                .post(post)
                                .user(user)
                                .build())
                );

        if (postLikeRepository.findByPostIdAndUserId(postId, userId).isPresent()) {
            nowLiked = true;
        } else {
            nowLiked = false;
        }

        return LikeResponse.of(nowLiked, postLikeRepository.countByPostId(postId));
    }

    @Override
    @Transactional(readOnly = true)
    public long getLikesCount(Long postId) {
        getPostEntityById(postId);
        return postLikeRepository.countByPostId(postId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getLikedUsers(Long postId) {
        getPostEntityById(postId);
        return postLikeRepository.findAllByPostIdOrderByLikedAtAsc(postId)
                .stream()
                .map(PostLike::getUser)
                .map(UserResponse::from)
                .toList();
    }

    private Post getPostEntityById(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException(Messages.POST_NOT_FOUND + postId));
    }
}
