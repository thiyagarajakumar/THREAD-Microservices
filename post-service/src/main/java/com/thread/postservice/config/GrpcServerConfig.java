
package com.thread.postservice.config;

import com.thread.postservice.grpc.PostGrpcServiceImpl;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerConfig {

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public Server grpcServer(PostGrpcServiceImpl postGrpcService) {

        return ServerBuilder
                .forPort(9083)
                .addService(postGrpcService)
                .build();
    }
}
