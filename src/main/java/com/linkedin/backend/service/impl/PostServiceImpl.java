package com.linkedin.backend.service.impl;

import com.linkedin.backend.dto.request.CreatePostRequest;
import com.linkedin.backend.dto.request.UpdatePostRequest;
import com.linkedin.backend.dto.response.CommentResponse;
import com.linkedin.backend.dto.response.PostResponse;
import com.linkedin.backend.dto.response.UserResponse;
import com.linkedin.backend.entity.Comment;
import com.linkedin.backend.entity.Post;
import com.linkedin.backend.entity.PostLike;
import com.linkedin.backend.entity.User;
import com.linkedin.backend.exception.ResourceNotFoundException;
import com.linkedin.backend.repository.CommentRepository;
import com.linkedin.backend.repository.PostLikeRepository;
import com.linkedin.backend.repository.PostRepository;
import com.linkedin.backend.service.PostService;
import com.linkedin.backend.service.UserService;
import com.linkedin.backend.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final UserService userService;

    @Override
    @Transactional
    public PostResponse createPost(CreatePostRequest request) {
        User author = userService.getUserEntityById(request.getUserId());

        Post post = Post.builder()
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .author(author)
                .build();

        Post savedPost = postRepository.save(post);
        return toPostResponse(savedPost);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toPostResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsByUser(Long userId) {
        userService.getUserEntityById(userId);
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toPostResponse)
                .toList();
    }

    @Override
    @Transactional
    public PostResponse updatePost(Long postId, UpdatePostRequest request) {
        Post post = getPostEntityById(postId);
        validatePostOwner(post, request.getUserId());

        post.setContent(request.getContent());
        post.setImageUrl(request.getImageUrl());

        return toPostResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePost(Long postId, Long userId) {
        Post post = getPostEntityById(postId);
        validatePostOwner(post, userId);

        postLikeRepository.deleteAllByPostId(postId);
        commentRepository.deleteAllByPostId(postId);
        postRepository.delete(post);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getFeed() {
        return getAllPosts();
    }

    private Post getPostEntityById(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException(Messages.POST_NOT_FOUND + postId));
    }

    private void validatePostOwner(Post post, Long userId) {
        if (!post.getAuthor().getId().equals(userId)) {
            throw new IllegalArgumentException(Messages.NOT_POST_OWNER);
        }
    }

    private PostResponse toPostResponse(Post post) {
        PostResponse response = PostResponse.baseFrom(post);

        List<PostLike> likes = postLikeRepository.findAllByPostIdOrderByLikedAtAsc(post.getId());
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId());

        response.setTotalLikes(likes.size());
        response.setTotalComments(comments.size());
        response.setLikedUsers(likes.stream()
                .map(PostLike::getUser)
                .map(UserResponse::from)
                .toList());
        response.setComments(comments.stream()
                .map(CommentResponse::from)
                .toList());

        return response;
    }
}
