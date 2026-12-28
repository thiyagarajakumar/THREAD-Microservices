
package com.thread.interaction_service.config;

import com.thread.postservice.grpc.PostServiceGrpcGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PostGrpcConfig {

    @Value("${grpc.post-service.host:localhost}")
    private String postServiceHost;

    @Value("${grpc.post-service.port:9083}")
    private int postServicePort;

    @Bean
    public ManagedChannel postServiceChannel() {

        return ManagedChannelBuilder
                .forAddress(postServiceHost, postServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public PostServiceGrpcGrpc.PostServiceGrpcBlockingStub postServiceStub(
            ManagedChannel postServiceChannel) {

        return PostServiceGrpcGrpc.newBlockingStub(postServiceChannel);
    }
}
