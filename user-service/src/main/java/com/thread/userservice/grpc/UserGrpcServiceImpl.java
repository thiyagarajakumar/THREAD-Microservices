package com.thread.userservice.grpc;

import com.thread.userservice.repository.UserProfileRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class UserGrpcServiceImpl extends UserServiceGrpcGrpc.UserServiceGrpcImplBase {

    private final UserProfileRepository repository;

    public UserGrpcServiceImpl(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public void checkUserExists(CheckUserRequest request, StreamObserver<CheckUserResponse> responseObserver) {
        boolean exists = repository.existsByUserId(request.getUserId());
        responseObserver.onNext(CheckUserResponse.newBuilder().setExists(exists).build());
        responseObserver.onCompleted();
    }

    @Override
    public void getUserById(GetUserRequest request, StreamObserver<GetUserResponse> responseObserver) {
        repository.findByUserId(request.getUserId()).ifPresentOrElse(user -> {
            GetUserResponse response = GetUserResponse.newBuilder()
                    .setUserId(user.getUserId())
                    .setUsername(user.getUsername() == null ? "" : user.getUsername())
                    .setDisplayName(user.getDisplayName() == null ? "" : user.getDisplayName())
                    .setBio(user.getBio() == null ? "" : user.getBio())
                    .setAvatarUrl(user.getAvatarUrl() == null ? "" : user.getAvatarUrl())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }, () -> responseObserver.onError(
                Status.NOT_FOUND
                        .withDescription("User profile not found: " + request.getUserId())
                        .asRuntimeException()
        ));
    }
}
