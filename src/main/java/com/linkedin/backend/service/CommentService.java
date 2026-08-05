package com.linkedin.backend.service;

import com.linkedin.backend.dto.request.CommentRequest;
import com.linkedin.backend.dto.response.CommentResponse;

import java.util.List;

public interface CommentService {

    CommentResponse addComment(Long postId, CommentRequest request);

    List<CommentResponse> getCommentsForPost(Long postId);
}
