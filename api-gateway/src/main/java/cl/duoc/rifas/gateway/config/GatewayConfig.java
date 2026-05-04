package cl.duoc.rifas.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

/**
 * Patrón: API Gateway Pattern
 * Patrón: Circuit Breaker (Resilience4j)
 *
 * Todas las rutas /api/rifas/** → rifa-service
 * Todas las rutas /api/users/** → user-service
 * Todas las rutas /api/notif/** → notification-service
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()

            // ── Rifa Service ──────────────────────────────
            .route("rifa-service", r -> r
                .path("/api/rifas/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .circuitBreaker(c -> c
                        .setName("rifaCircuitBreaker")
                        .setFallbackUri("forward:/fallback/rifa"))
                    .requestRateLimiter(rl -> rl
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(ipKeyResolver())))
                .uri("lb://rifa-service"))

            // ── User Service ──────────────────────────────
            .route("user-service", r -> r
                .path("/api/users/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .circuitBreaker(c -> c
                        .setName("userCircuitBreaker")
                        .setFallbackUri("forward:/fallback/user")))
                .uri("lb://user-service"))

            // ── Notification Service ──────────────────────
            .route("notification-service", r -> r
                .path("/api/notifications/**")
                .filters(f -> f.stripPrefix(1))
                .uri("lb://notification-service"))

            .build();
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter redisRateLimiter() {
        return new org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter(10, 20);
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.KeyResolver ipKeyResolver() {
        return exchange -> reactor.core.publisher.Mono.just(
            exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
        );
    }
}
