package org.banque.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("clients", r -> r.path("/clients/**")
                        .filters(f -> f.addRequestHeader("X-Banque-Gateway", "true")
                                .addResponseHeader("X-Passage-Gateway", "api-gateway"))
                        .uri("lb://clients-service"))
                .route("comptes", r -> r.path("/comptes/**")
                        .filters(f -> f.addRequestHeader("X-Banque-Gateway", "true")
                                .addResponseHeader("X-Passage-Gateway", "api-gateway"))
                        .uri("lb://comptes-service"))
                .route("virements", r -> r.path("/virements/**")
                        .filters(f -> f.addRequestHeader("X-Banque-Gateway", "true")
                                .addResponseHeader("X-Passage-Gateway", "api-gateway"))
                        .uri("lb://virements-service"))
                .route("banque", r -> r.path("/banque/**")
                        .filters(f -> f.addResponseHeader("X-Passage-Gateway", "api-gateway"))
                        .uri("http://localhost:8290"))
                .build();
    }
}