package cl.duoc.rifas.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Patrón Arquitectónico: API Gateway
 * Punto de entrada único para todos los microservicios.
 * Implementa: Rate Limiting, Circuit Breaker, Routing.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
