package cl.duoc.rifas.notification.config;

import cl.duoc.rifas.notification.listener.RedisRifaListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

/**
 * Configura el subscriber de Redis Pub/Sub.
 * Escucha el canal "rifas:notificaciones" publicado por rifa-service.
 */
@Configuration
public class RedisSubscriberConfig {

    @Bean
    public RedisMessageListenerContainer redisContainer(
            RedisConnectionFactory factory,
            RedisRifaListener listener) {

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        container.addMessageListener(
            new MessageListenerAdapter(listener, "onMessage"),
            new PatternTopic("rifas:notificaciones")
        );
        return container;
    }
}
