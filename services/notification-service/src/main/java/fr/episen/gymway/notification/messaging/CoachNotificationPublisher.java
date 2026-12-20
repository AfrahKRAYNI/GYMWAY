package fr.episen.gymway.notification.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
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
    private final ObjectMapper objectMapper;
    private final String exchange;

    public CoachNotificationPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper,
                                      @Value("${gymway.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
    }

    public void publish(CoachNotification notification) {
        rabbitTemplate.send(exchange, RabbitConfig.ROUTING_KEY_COACH, MessageBuilder.withBody(toJson(notification))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .build());
        log.info("Notification {} envoyée au coach {} (séance {})",
                notification.kind(), notification.coachId(), notification.sessionId());
    }

    private byte[] toJson(CoachNotification notification) {
        try {
            return objectMapper.writeValueAsBytes(notification);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Notification impossible à sérialiser", e);
        }
    }
}
