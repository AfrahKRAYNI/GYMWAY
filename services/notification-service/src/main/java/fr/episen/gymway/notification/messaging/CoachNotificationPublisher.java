package fr.episen.gymway.notification.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Binding.DestinationType;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.episen.gymway.notification.config.RabbitConfig;
import fr.episen.gymway.notification.event.CoachNotification;

@Component
public class CoachNotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(CoachNotificationPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final AmqpAdmin amqpAdmin;
    private final ObjectMapper objectMapper;
    private final String exchange;

    public CoachNotificationPublisher(RabbitTemplate rabbitTemplate, AmqpAdmin amqpAdmin, ObjectMapper objectMapper,
                                      @Value("${gymway.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.amqpAdmin = amqpAdmin;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
    }

    public void publish(CoachNotification notification) {
        String coachQueue = declareCoachQueue(notification.coachId().toString());
        rabbitTemplate.send(exchange, coachQueue, MessageBuilder.withBody(toJson(notification))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build());
        log.info("Notification {} déposée pour le coach {} (séance {})",
                notification.kind(), notification.coachId(), notification.sessionId());
    }

    // La file existe dès la première notification : elle attend le coach s'il n'est pas connecté.
    private String declareCoachQueue(String coachId) {
        Queue queue = RabbitConfig.coachQueue(coachId);
        amqpAdmin.declareQueue(queue);
        amqpAdmin.declareBinding(new Binding(queue.getName(), DestinationType.QUEUE, exchange, queue.getName(), null));
        return queue.getName();
    }

    private byte[] toJson(CoachNotification notification) {
        try {
            return objectMapper.writeValueAsBytes(notification);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Notification impossible à sérialiser", e);
        }
    }
}
