package fr.episen.gymway.notification.messaging;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.episen.gymway.notification.config.RabbitConfig;
import fr.episen.gymway.notification.event.BookingCreatedEvent;
import fr.episen.gymway.notification.event.SessionEmptyAlertEvent;
import fr.episen.gymway.notification.service.CoachNotificationFactory;

@Component
public class PlanningEventsListener {

    private static final Logger log = LoggerFactory.getLogger(PlanningEventsListener.class);

    private final CoachNotificationFactory factory;
    private final CoachNotificationPublisher publisher;
    private final ObjectMapper objectMapper;

    public PlanningEventsListener(CoachNotificationFactory factory,
                                  CoachNotificationPublisher publisher,
                                  ObjectMapper objectMapper) {
        this.factory = factory;
        this.publisher = publisher;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${gymway.notification.queue}")
    public void onMessage(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();

        switch (routingKey) {
            case RabbitConfig.ROUTING_KEY_BOOKING_CREATED -> {
                BookingCreatedEvent event = read(message, BookingCreatedEvent.class);
                log.info("booking.created reçu : réservation {} sur la séance {}",
                        event.bookingId(), event.sessionId());
                if (event.coachId() == null) {
                    log.info("Séance {} sans coach : pas de notification", event.sessionId());
                    return;
                }
                publisher.publish(factory.newBooking(event));
            }
            case RabbitConfig.ROUTING_KEY_SESSION_EMPTY_ALERT -> {
                SessionEmptyAlertEvent event = read(message, SessionEmptyAlertEvent.class);
                log.info("session.empty-alert reçu : séance {}", event.sessionId());
                if (event.coachId() == null) {
                    log.info("Séance {} sans coach : pas de notification", event.sessionId());
                    return;
                }
                publisher.publish(factory.emptySession(event));
            }
            default -> log.warn("Événement ignoré, clé de routage inattendue : {}", routingKey);
        }
    }

    private <T> T read(Message message, Class<T> type) {
        try {
            return objectMapper.readValue(message.getBody(), type);
        } catch (IOException e) {
            throw new AmqpRejectAndDontRequeueException("JSON invalide pour " + type.getSimpleName(), e);
        }
    }
}
