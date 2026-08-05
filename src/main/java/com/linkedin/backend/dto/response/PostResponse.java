package com.linkedin.backend.dto.response;

import com.linkedin.backend.entity.Post;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostResponse {

    private Long postId;
    private String content;
    private String imageUrl;
    private LocalDateTime createdAt;

    private Long authorId;
    private String authorName;
    private String authorHeadline;
    private String authorProfileImage;

    private long totalLikes;
    private long totalComments;

    private List<UserResponse> likedUsers;
    private List<CommentResponse> comments;

    public static PostResponse baseFrom(Post post) {
        return PostResponse.builder()
                .postId(post.getId())
                .content(post.getContent())
                .imageUrl(post.getImageUrl())
                .createdAt(post.getCreatedAt())
                .authorId(post.getAuthor().getId())
                .authorName(post.getAuthor().getName())
                .authorHeadline(post.getAuthor().getHeadline())
                .authorProfileImage(post.getAuthor().getProfileImage())
                .build();
    }
}
