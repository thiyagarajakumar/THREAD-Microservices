
package com.thread.api_gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.web.servlet.function.RequestPredicates.path;

@Configuration
public class GatewayConfig {

    @Value("${cors.allowed-origins:http://localhost:5173,http://localhost:3000,http://localhost}")
    private String[] allowedOrigins;

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(allowedOrigins)
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {

        return route("auth-service")
                .route(path("/api/auth/**").or(path("/api/admin/**")), http())
                .filter(lb("AUTH-SERVICE"))
                .build()

            .and(route("user-service")
                .route(path("/api/users/**").or(path("/api/user/**")), http())
                .filter(lb("USER-SERVICE"))
                .build())

            .and(route("post-service")
                .route(path("/api/posts/**"), http())
                .filter(lb("POST-SERVICE"))
                .build())

            .and(route("follow-service")
                .route(path("/api/follows/**"), http())
                .filter(lb("FOLLOW-SERVICE"))
                .build())

            .and(route("interaction-service")
                .route(path("/api/interactions/**"), http())
                .filter(lb("INTERACTION-SERVICE"))
                .build())

            .and(route("feed-service")
                .route(path("/api/feeds/**").or(path("/api/feed/**")), http())
                .filter(lb("FEED-SERVICE"))
                .build())

            .and(route("notification-service")
                .route(path("/api/notifications/**"), http())
                .filter(lb("NOTIFICATION-SERVICE"))
                .build())

            .and(route("search-service")
                .route(path("/api/search/**"), http())
                .filter(lb("SEARCH-SERVICE"))
                .build());
    }
}
