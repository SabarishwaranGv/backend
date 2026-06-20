package com.matrimony.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                        .route("auth-ui", r -> r
                        .path("/login", "/register", "/dashboard")
                        .uri("lb://auth-service"))
             
                .route("payment-ui", r -> r
                        .path("/payment")
                        .uri("lb://payment-service"))
                
                .route("auth-api", r -> r
                        .path("/auth-service/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://auth-service"))

                .route("user-api", r -> r
                        .path("/user-service/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://user-service"))

                .route("match-api", r -> r
                        .path("/match-service/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://match-service"))

                .route("payment-api", r -> r
                        .path("/payment-service/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://payment-service"))
                .build();
    }
}