package com.linkedin.backend.controller;

import com.linkedin.backend.dto.request.CommentRequest;
import com.linkedin.backend.dto.request.CreatePostRequest;
import com.linkedin.backend.dto.request.LikeRequest;
import com.linkedin.backend.dto.request.UpdatePostRequest;
import com.linkedin.backend.dto.response.ApiResponse;
import com.linkedin.backend.dto.response.CommentResponse;
import com.linkedin.backend.dto.response.LikeResponse;
import com.linkedin.backend.dto.response.PostResponse;
import com.linkedin.backend.dto.response.UserResponse;
import com.linkedin.backend.service.CommentService;
import com.linkedin.backend.service.LikeService;
import com.linkedin.backend.service.PostService;
import com.linkedin.backend.util.Messages;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final LikeService likeService;
    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> createPost(@Valid @RequestBody CreatePostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(postService.createPost(request), Messages.POST_CREATED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PostResponse>>> getAllPosts() {
        return ResponseEntity.ok(ApiResponse.success(postService.getAllPosts()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<PostResponse>>> getPostsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(postService.getPostsByUser(userId)));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody UpdatePostRequest request) {
        return ResponseEntity.ok(ApiResponse.success(postService.updatePost(postId, request), Messages.POST_UPDATED));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable Long postId,
            @RequestBody Map<String, Long> request) {
        postService.deletePost(postId, request.get("userId"));
        return ResponseEntity.ok(ApiResponse.success(null, Messages.POST_DELETED));
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<ApiResponse<LikeResponse>> toggleLike(
            @PathVariable Long postId,
            @Valid @RequestBody LikeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(likeService.toggleLike(postId, request.getUserId())));
    }

    @GetMapping("/{postId}/likes")
    public ResponseEntity<ApiResponse<Long>> getLikesCount(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.success(likeService.getLikesCount(postId)));
    }

    @GetMapping("/{postId}/liked-users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getLikedUsers(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.success(likeService.getLikedUsers(postId)));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(commentService.addComment(postId, request), Messages.COMMENT_ADDED));
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getCommentsForPost(postId)));
    }
}
