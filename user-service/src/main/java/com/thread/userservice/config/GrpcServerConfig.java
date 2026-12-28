package com.thread.userservice.config;

import com.thread.userservice.grpc.UserGrpcServiceImpl;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerConfig {

    @Value("${grpc.server.port:9082}")
    private int grpcPort;

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public Server grpcServer(UserGrpcServiceImpl userGrpcService) {
        return ServerBuilder
                .forPort(grpcPort)
                .addService(userGrpcService)
                .build();
    }
}
