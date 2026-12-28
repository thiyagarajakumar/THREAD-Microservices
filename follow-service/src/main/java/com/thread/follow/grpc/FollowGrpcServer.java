package com.thread.follow.grpc;

import com.thread.follow.service.FollowService;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

@Service
public class FollowGrpcServer
        extends FollowGrpcServiceGrpc.FollowGrpcServiceImplBase {

    private final FollowService followService;

    public FollowGrpcServer(FollowService followService) {
        this.followService = followService;
    }

    // 1. Get Following Users
    @Override
    public void getFollowingUsers(
            FollowingRequest request,
            StreamObserver<FollowingResponse> responseObserver) {

        try {

            Long userId = request.getUserId();

            if (userId <= 0) {
                responseObserver.onError(
                    Status.INVALID_ARGUMENT
                        .withDescription("Invalid user ID")
                        .asRuntimeException()
                );
                return;
            }

            List<Long> followingUserIds =
                    followService.getFollowing(userId)
                            .stream()
                            .map(follow -> follow.getFollowingId())
                            .toList();

            FollowingResponse response =
                    FollowingResponse.newBuilder()
                            .addAllUserIds(followingUserIds)
                            .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {

            responseObserver.onError(
                Status.INTERNAL
                    .withDescription("Unable to fetch following users")
                    .withCause(e)
                    .asRuntimeException()
            );
        }
    }

    // 2. Get Friends of Friends
    @Override
    public void getFriendsOfFriends(
            FollowingRequest request,
            StreamObserver<FollowingResponse> responseObserver) {

        try {

            Long userId = request.getUserId();

            if (userId <= 0) {
                responseObserver.onError(
                    Status.INVALID_ARGUMENT
                        .withDescription("Invalid user ID")
                        .asRuntimeException()
                );
                return;
            }

            // Step 1: Get users followed by current user
            List<Long> followingUserIds =
                    followService.getFollowing(userId)
                            .stream()
                            .map(follow -> follow.getFollowingId())
                            .toList();

            // Step 2: Store recommended IDs without duplicates
            Set<Long> friendsOfFriends = new LinkedHashSet<>();

            // Step 3: Get following users of each followed user
            for (Long followingUserId : followingUserIds) {

                List<Long> secondLevelIds =
                        followService.getFollowing(followingUserId)
                                .stream()
                                .map(follow -> follow.getFollowingId())
                                .toList();

                friendsOfFriends.addAll(secondLevelIds);
            }

            // Step 4: Exclude current user
            friendsOfFriends.remove(userId);

            // Step 5: Exclude users already followed by current user
            friendsOfFriends.removeAll(followingUserIds);

            // Step 6: Build response
            FollowingResponse response =
                    FollowingResponse.newBuilder()
                            .addAllUserIds(friendsOfFriends)
                            .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {

            responseObserver.onError(
                Status.INTERNAL
                    .withDescription("Unable to fetch friends of friends")
                    .withCause(e)
                    .asRuntimeException()
            );
        }
    }
}