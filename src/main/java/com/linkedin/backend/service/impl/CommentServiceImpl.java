package com.linkedin.backend.service.impl;

import com.linkedin.backend.dto.request.CommentRequest;
import com.linkedin.backend.dto.response.CommentResponse;
import com.linkedin.backend.entity.Comment;
import com.linkedin.backend.entity.Post;
import com.linkedin.backend.entity.User;
import com.linkedin.backend.exception.ResourceNotFoundException;
import com.linkedin.backend.repository.CommentRepository;
import com.linkedin.backend.repository.PostRepository;
import com.linkedin.backend.service.CommentService;
import com.linkedin.backend.service.UserService;
import com.linkedin.backend.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserService userService;

    @Override
    @Transactional
    public CommentResponse addComment(Long postId, CommentRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException(Messages.POST_NOT_FOUND + postId));
        User user = userService.getUserEntityById(request.getUserId());

        Comment comment = Comment.builder()
                .content(request.getContent())
                .post(post)
                .user(user)
                .build();

        return CommentResponse.from(commentRepository.save(comment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsForPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException(Messages.POST_NOT_FOUND + postId);
        }
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(CommentResponse::from)
                .toList();
    }
}
