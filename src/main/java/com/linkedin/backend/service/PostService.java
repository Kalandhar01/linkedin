package com.linkedin.backend.service;

import com.linkedin.backend.dto.request.CreatePostRequest;
import com.linkedin.backend.dto.request.UpdatePostRequest;
import com.linkedin.backend.dto.response.PostResponse;

import java.util.List;

public interface PostService {

    PostResponse createPost(CreatePostRequest request);

    List<PostResponse> getAllPosts();

    List<PostResponse> getPostsByUser(Long userId);

    PostResponse updatePost(Long postId, UpdatePostRequest request);

    void deletePost(Long postId, Long userId);

    List<PostResponse> getFeed();
}
