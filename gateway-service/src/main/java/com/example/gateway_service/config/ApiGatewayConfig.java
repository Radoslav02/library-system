package com.example.gateway_service.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-clean", r -> r.path("/auth/**")
                        .uri("lb://user-service"))
                .route("user-service", r -> r.path("/user-service/**")
                        .filters(f -> f.rewritePath("/user-service/(?<segment>.*)", "/${segment}"))
                        .uri("lb://user-service"))
                .route("book-service", r -> r.path("/book-service/**")
                        .filters(f -> f.rewritePath("/book-service/(?<segment>.*)", "/${segment}"))
                        .uri("lb://book-service"))
                .route("rental-service", r -> r.path("/rental-service/**")
                        .filters(f -> f.rewritePath("/rental-service/(?<segment>.*)", "/${segment}"))
                        .uri("lb://rental-service"))
                .build();
    }
}
