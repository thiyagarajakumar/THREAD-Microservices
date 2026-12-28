
package com.thread.interaction_service.config;

import com.thread.postservice.grpc.PostServiceGrpcGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PostGrpcConfig {

    @Bean
    public ManagedChannel postServiceChannel() {

        return ManagedChannelBuilder
                .forAddress("localhost", 9083)
                .usePlaintext()
                .build();
    }

    @Bean
    public PostServiceGrpcGrpc.PostServiceGrpcBlockingStub postServiceStub(
            ManagedChannel postServiceChannel) {

        return PostServiceGrpcGrpc.newBlockingStub(postServiceChannel);
    }
}
