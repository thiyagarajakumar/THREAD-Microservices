package com.thread.feed.client;

import com.thread.feed.dto.FeedPostDTO;
import com.thread.feed.dto.FeedPostsResponse;
import com.thread.postservice.grpc.GetPostsByAuthorIdsRequest;
import com.thread.postservice.grpc.GetPostsResponse;
import com.thread.postservice.grpc.GetRecentPostsRequest;
import com.thread.postservice.grpc.PostServiceGrpcGrpc;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PostGrpcClient {

    private final PostServiceGrpcGrpc.PostServiceGrpcBlockingStub postStub;

    public PostGrpcClient(PostServiceGrpcGrpc.PostServiceGrpcBlockingStub postStub) {
        this.postStub = postStub;
    }

    public FeedPostsResponse getPostsByAuthorIds(Long userId, List<Long> authorIds, int page, int size) {
        if (authorIds == null || authorIds.isEmpty()) {
            return new FeedPostsResponse(userId, List.of(), page, size, 0L, 0);
        }
        GetPostsResponse response = postStub.getPostsByAuthorIds(
                GetPostsByAuthorIdsRequest.newBuilder()
                        .addAllAuthorIds(authorIds)
                        .setPage(page)
                        .setSize(size)
                        .build()
        );
        return toFeedPostsResponse(userId, response, page, size);
    }

    public FeedPostsResponse getRecentPosts(Long userId, int page, int size) {
        GetPostsResponse response = postStub.getRecentPosts(
                GetRecentPostsRequest.newBuilder()
                        .setPage(page)
                        .setSize(size)
                        .build()
        );
        return toFeedPostsResponse(userId, response, page, size);
    }

    private FeedPostsResponse toFeedPostsResponse(Long userId, GetPostsResponse response, int page, int size) {
        List<FeedPostDTO> posts = response.getPostsList().stream()
                .map(p -> new FeedPostDTO(
                        p.getId(),
                        p.getAuthorId(),
                        p.getContent(),
                        p.getImageUrl(),
                        p.getCreatedAt()
                ))
                .toList();
        return new FeedPostsResponse(
                userId,
                posts,
                page,
                size,
                response.getTotalElements(),
                response.getTotalPages()
        );
    }
}
