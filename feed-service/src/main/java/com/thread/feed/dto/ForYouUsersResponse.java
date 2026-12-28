package com.thread.feed.dto;

import java.util.List;

public record ForYouUsersResponse(
        Long userId,
        List<Long> userIds,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}