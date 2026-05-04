package cl.duoc.rifas.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Microservicio de Notificaciones.
 * Escucha Redis Pub/Sub y reenvía eventos via WebSocket al frontend.
 *
 * Patrón demostrado: Observer (Redis Pub/Sub → WebSocket broadcast)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
