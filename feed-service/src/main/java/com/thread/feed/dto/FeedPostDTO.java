package com.thread.feed.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedPostDTO {
    private Long id;
    private Long authorId;
    private String content;
    private String imageUrl;
    private String createdAt;
}
