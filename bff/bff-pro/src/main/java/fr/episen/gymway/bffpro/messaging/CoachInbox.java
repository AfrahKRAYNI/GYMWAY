package fr.episen.gymway.bffpro.messaging;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Binding.DestinationType;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.episen.gymway.bffpro.config.RabbitConfig;
import fr.episen.gymway.bffpro.ws.CoachSessionRegistry;

import jakarta.annotation.PreDestroy;

/**
 * Lit la file durable d'un coach uniquement pendant qu'il est connecté :
 * le reste du temps, ses notifications attendent dans RabbitMQ.
 */
@Component
public class CoachInbox {

    private static final Logger log = LoggerFactory.getLogger(CoachInbox.class);
    private static final int PREFETCH = 10;

    private final ConnectionFactory connectionFactory;
    private final AmqpAdmin amqpAdmin;
    private final CoachNotificationListener listener;
    private final CoachSessionRegistry registry;
    private final String exchange;
    private final Map<String, SimpleMessageListenerContainer> containers = new HashMap<>();

    public CoachInbox(ConnectionFactory connectionFactory, AmqpAdmin amqpAdmin, CoachNotificationListener listener,
                      CoachSessionRegistry registry, @Value("${gymway.events.exchange}") String exchange) {
        this.connectionFactory = connectionFactory;
        this.amqpAdmin = amqpAdmin;
        this.listener = listener;
        this.registry = registry;
        this.exchange = exchange;
    }

    public synchronized void open(String coachId) {
        if (containers.containsKey(coachId)) {
            return;
        }
        Queue queue = RabbitConfig.coachQueue(coachId);
        amqpAdmin.declareQueue(queue);
        amqpAdmin.declareBinding(new Binding(queue.getName(), DestinationType.QUEUE, exchange, queue.getName(), null));

        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
        container.setQueueNames(queue.getName());
        container.setPrefetchCount(PREFETCH);
        container.setMessageListener(listener::onMessage);
        container.afterPropertiesSet();
        container.start();
        containers.put(coachId, container);
        log.info("Lecture de la file {} démarrée", queue.getName());
    }

    // Vérifié sous verrou : un autre onglet du coach a pu se connecter entre-temps.
    public synchronized void closeIfUnused(String coachId) {
        if (registry.connectionCount(coachId) > 0) {
            return;
        }
        SimpleMessageListenerContainer container = containers.remove(coachId);
        if (container != null) {
            container.destroy();
            log.info("Lecture de la file du coach {} arrêtée", coachId);
        }
    }

    @PreDestroy
    public synchronized void closeAll() {
        containers.values().forEach(SimpleMessageListenerContainer::destroy);
        containers.clear();
    }
}
