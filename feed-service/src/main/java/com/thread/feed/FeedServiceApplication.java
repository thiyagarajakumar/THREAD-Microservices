package com.thread.feed;

import com.thread.follow.grpc.FollowGrpcServiceGrpc;
import com.thread.postservice.grpc.PostServiceGrpcGrpc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.client.ImportGrpcClients;

@SpringBootApplication
@ImportGrpcClients(
    target = "follow-service",
    types = FollowGrpcServiceGrpc.FollowGrpcServiceBlockingStub.class
)
@ImportGrpcClients(
    target = "post-service",
    types = PostServiceGrpcGrpc.PostServiceGrpcBlockingStub.class
)
public class FeedServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeedServiceApplication.class, args);
    }
}
