package fr.episen.gymway.bffpro.messaging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.episen.gymway.bffpro.ws.CoachSessionRegistry;

/**
 * Reçoit notification.coach et la pousse, telle quelle, aux WebSocket du coach concerné.
 */
@Component
public class CoachNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(CoachNotificationListener.class);

    private final CoachSessionRegistry registry;
    private final ObjectMapper objectMapper;

    public CoachNotificationListener(CoachSessionRegistry registry, ObjectMapper objectMapper) {
        this.registry = registry;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "#{coachNotificationsQueue.name}")
    public void onMessage(Message message) {
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        JsonNode json;
        try {
            json = objectMapper.readTree(payload);
        } catch (IOException e) {
            throw new AmqpRejectAndDontRequeueException("notification.coach : JSON invalide", e);
        }

        String coachId = json.path("coachId").asText(null);
        if (coachId == null || coachId.isBlank()) {
            log.warn("notification.coach ignorée : pas de coachId");
            return;
        }

        int sent = registry.sendTo(coachId, payload);
        if (sent > 0) {
            log.info("Notification {} transmise au coach {} ({} connexion(s))",
                    json.path("kind").asText(), coachId, sent);
        } else {
            log.debug("Coach {} non connecté sur cette instance : notification non transmise", coachId);
        }
    }
}
