package com.thread.feed.service;

import com.thread.feed.client.FollowGrpcClient;
import com.thread.feed.client.PostGrpcClient;
import com.thread.feed.dto.FeedPostsResponse;
import com.thread.feed.dto.FollowingUsersResponse;
import com.thread.feed.dto.ForYouUsersResponse;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedService {

    private final FollowGrpcClient followGrpcClient;
    private final PostGrpcClient postGrpcClient;

    public FeedService(FollowGrpcClient followGrpcClient, PostGrpcClient postGrpcClient) {
        this.followGrpcClient = followGrpcClient;
        this.postGrpcClient = postGrpcClient;
    }

    // Following Feed (actual posts from followed users via gRPC)
    public FeedPostsResponse getFollowingPostsFeed(Long userId, int page, int size) {
        List<Long> followingIds = followGrpcClient.getFollowingUsers(userId);
        return postGrpcClient.getPostsByAuthorIds(userId, followingIds, page, size);
    }

    // For You Feed (friends-of-friends posts via gRPC, falling back to recent posts)
    public FeedPostsResponse getForYouPostsFeed(Long userId, int page, int size) {
        List<Long> fofIds = followGrpcClient.getFriendsOfFriends(userId);
        if (fofIds == null || fofIds.isEmpty()) {
            return postGrpcClient.getRecentPosts(userId, page, size);
        }
        return postGrpcClient.getPostsByAuthorIds(userId, fofIds, page, size);
    }

    // Recent Feed (actual posts via gRPC)
    public FeedPostsResponse getRecentPostsFeed(int page, int size) {
        return postGrpcClient.getRecentPosts(null, page, size);
    }

    // Preserved user-ID only endpoints
    public FollowingUsersResponse getFollowingUsersFeed(Long userId, int page, int size) {
        List<Long> allUserIds = followGrpcClient.getFollowingUsers(userId);
        long totalElements = allUserIds.size();
        long start = (long) page * size;
        int fromIndex = (int) Math.min(start, totalElements);
        int toIndex = (int) Math.min(start + size, totalElements);
        List<Long> paginatedUserIds = allUserIds.subList(fromIndex, toIndex);
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new FollowingUsersResponse(userId, paginatedUserIds, page, size, totalElements, totalPages);
    }

    public ForYouUsersResponse getForYouUsersFeed(Long userId, int page, int size) {
        List<Long> allUserIds = followGrpcClient.getFriendsOfFriends(userId);
        long totalElements = allUserIds.size();
        long start = (long) page * size;
        int fromIndex = (int) Math.min(start, totalElements);
        int toIndex = (int) Math.min(start + size, totalElements);
        List<Long> paginatedUserIds = allUserIds.subList(fromIndex, toIndex);
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new ForYouUsersResponse(userId, paginatedUserIds, page, size, totalElements, totalPages);
    }
}
