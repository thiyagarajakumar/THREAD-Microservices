package com.thread.feed.service;

import com.thread.feed.client.FollowGrpcClient;
import com.thread.feed.dto.FollowingUsersResponse;
import com.thread.feed.dto.ForYouUsersResponse;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedService {

    private final FollowGrpcClient followGrpcClient;

    public FeedService(FollowGrpcClient followGrpcClient) {
        this.followGrpcClient = followGrpcClient;
    }

    // Following Feed
    public FollowingUsersResponse getFollowingFeed(
            Long userId, int page, int size) {

        List<Long> allUserIds =
                followGrpcClient.getFollowingUsers(userId);

        long totalElements = allUserIds.size();

        long start = (long) page * size;

        int fromIndex = (int) Math.min(start, totalElements);
        int toIndex = (int) Math.min(start + size, totalElements);

        List<Long> paginatedUserIds =
                allUserIds.subList(fromIndex, toIndex);

        int totalPages = (int) Math.ceil(
                (double) totalElements / size
        );

        return new FollowingUsersResponse(
                userId,
                paginatedUserIds,
                page,
                size,
                totalElements,
                totalPages
        );
    }

    // For You Feed
    public ForYouUsersResponse getForYouFeed(
            Long userId, int page, int size) {

        // Get Friends of Friends IDs through gRPC
        List<Long> allUserIds =
                followGrpcClient.getFriendsOfFriends(userId);

        long totalElements = allUserIds.size();

        // Pagination
        long start = (long) page * size;

        int fromIndex = (int) Math.min(start, totalElements);
        int toIndex = (int) Math.min(start + size, totalElements);

        List<Long> paginatedUserIds =
                allUserIds.subList(fromIndex, toIndex);

        int totalPages = (int) Math.ceil(
                (double) totalElements / size
        );

        return new ForYouUsersResponse(
                userId,
                paginatedUserIds,
                page,
                size,
                totalElements,
                totalPages
        );
    }

    public String getRecentFeed(int page, int size) {
        return "Recent feed implementation is pending";
    }

    public String getTrendingFeed(int page, int size) {
        return "Trending feed implementation is pending";
    }
}