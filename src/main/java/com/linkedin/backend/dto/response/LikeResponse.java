package com.linkedin.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LikeResponse {

    private boolean liked;
    private long likes;

    public static LikeResponse of(boolean liked, long likes) {
        return LikeResponse.builder()
                .liked(liked)
                .likes(likes)
                .build();
    }
}
