package fr.episen.gymway.user.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class UserEventPublisher {

    public static final String USER_REGISTERED = "user.registered";

    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    private final RabbitTemplate rabbit;
    private final String exchange;

    public UserEventPublisher(RabbitTemplate rabbit, @Value("${gymway.events.exchange}") String exchange) {
        this.rabbit = rabbit;
        this.exchange = exchange;
    }

    public void publishUserRegistered(UserProfile profile) {
        UserRegisteredEvent event = new UserRegisteredEvent(
            UUID.randomUUID(), USER_REGISTERED, Instant.now(),
            profile.getId(), profile.getEmail(), profile.getFirstName());
        try {
            rabbit.convertAndSend(exchange, USER_REGISTERED, event);
        } catch (AmqpException e) {
            log.error("Impossible de publier {} pour l'utilisateur {}", USER_REGISTERED, profile.getId(), e);
        }
    }

    public record UserRegisteredEvent(
        UUID eventId,
        String type,
        Instant occurredAt,
        UUID userId,
        String email,
        String firstName
    ) {
    }
}
