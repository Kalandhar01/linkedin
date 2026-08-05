package com.linkedin.backend.controller;

import com.linkedin.backend.dto.response.ApiResponse;
import com.linkedin.backend.dto.response.PostResponse;
import com.linkedin.backend.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final PostService postService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PostResponse>>> getFeed() {
        return ResponseEntity.ok(ApiResponse.success(postService.getFeed()));
    }
}
