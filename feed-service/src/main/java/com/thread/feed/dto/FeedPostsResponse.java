package com.thread.feed.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedPostsResponse {
    private Long userId;
    private List<FeedPostDTO> posts;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
