
package com.thread.interaction_service.dto;

import java.time.LocalDateTime;

public class MessageResponseDTO {

    private Long id;
    private Long senderId;
    private Long receiverId;
    private String content;
    private boolean read;
    private LocalDateTime createdAt;

    public MessageResponseDTO(
            Long id,
            Long senderId,
            Long receiverId,
            String content,
            boolean read,
            LocalDateTime createdAt) {

        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.read = read;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getSenderId() {
        return senderId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public String getContent() {
        return content;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
