package com.thread.feed.client;

import com.thread.follow.grpc.FollowGrpcServiceGrpc;
import com.thread.follow.grpc.FollowingRequest;
import com.thread.follow.grpc.FollowingResponse;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FollowGrpcClient {

    private final FollowGrpcServiceGrpc.FollowGrpcServiceBlockingStub followStub;

    public FollowGrpcClient(
            FollowGrpcServiceGrpc.FollowGrpcServiceBlockingStub followStub) {
        this.followStub = followStub;
    }

    // Get Following Users
    public List<Long> getFollowingUsers(Long userId) {

        FollowingRequest request = FollowingRequest.newBuilder()
                .setUserId(userId)
                .build();

        FollowingResponse response =
                followStub.getFollowingUsers(request);

        return response.getUserIdsList();
    }

    // Get Friends of Friends
    public List<Long> getFriendsOfFriends(Long userId) {

        FollowingRequest request = FollowingRequest.newBuilder()
                .setUserId(userId)
                .build();

        FollowingResponse response =
                followStub.getFriendsOfFriends(request);

        return response.getUserIdsList();
    }
}