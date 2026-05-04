package cl.duoc.rifas.rifa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Microservicio principal de gestión de rifas.
 *
 * Patrones demostrados:
 *  - Factory      → RifaFactory
 *  - Strategy     → SorteoStrategy
 *  - Builder      → RifaBuilder
 *  - Observer     → ApplicationEventPublisher / @EventListener
 *  - Repository   → RifaRepository (Spring Data JPA)
 *  - Decorator    → LoggingRifaService
 *  - Singleton    → Beans de Spring
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableAsync
public class RifaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RifaServiceApplication.class, args);
    }
}
