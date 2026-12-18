package fr.episen.gymway.notification.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.episen.gymway.notification.config.RabbitConfig;
import fr.episen.gymway.notification.event.CoachNotification;

@Component
public class CoachNotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(CoachNotificationPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public CoachNotificationPublisher(RabbitTemplate rabbitTemplate,
                                      @Value("${gymway.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    public void publish(CoachNotification notification) {
        rabbitTemplate.convertAndSend(exchange, RabbitConfig.ROUTING_KEY_COACH, notification);
        log.info("Notification {} envoyée au coach {} (séance {})",
                notification.kind(), notification.coachId(), notification.sessionId());
    }
}
