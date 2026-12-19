package net.youssfi.gatewayservice.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Variante pédagogique des routes statiques, activable avec le profil java-routes. */
@Configuration
@Profile("java-routes")
public class JavaRoutesConfiguration {
    @Bean
    RouteLocator staticRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("customer-static-java", route -> route.path("/api/customers/**")
                        .uri("lb://CUSTOMER-SERVICE"))
                .route("inventory-static-java", route -> route.path("/api/products/**")
                        .uri("lb://INVENTORY-SERVICE"))
                .route("billing-static-java", route -> route.path("/api/bills/**")
                        .uri("lb://BILLING-SERVICE"))
                .build();
    }
}
