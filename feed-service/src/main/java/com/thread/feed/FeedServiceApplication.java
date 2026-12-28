package com.thread.feed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.client.ImportGrpcClients;

import com.thread.follow.grpc.FollowGrpcServiceGrpc;

@SpringBootApplication
@ImportGrpcClients(
    target = "follow-service",
    types = FollowGrpcServiceGrpc.FollowGrpcServiceBlockingStub.class
)
public class FeedServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeedServiceApplication.class, args);
    }
}