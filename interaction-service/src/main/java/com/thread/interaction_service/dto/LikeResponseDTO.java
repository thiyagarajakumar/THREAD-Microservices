
package com.thread.interaction_service.dto;

import java.time.LocalDateTime;

public class LikeResponseDTO {

    private final Long id;
    private final Long userId;
    private final Long postId;
    private final LocalDateTime createdAt;

    public LikeResponseDTO(
            Long id,
            Long userId,
            Long postId,
            LocalDateTime createdAt) {

        this.id = id;
        this.userId = userId;
        this.postId = postId;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getPostId() {
        return postId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
