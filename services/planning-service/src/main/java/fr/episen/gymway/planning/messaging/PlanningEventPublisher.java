package fr.episen.gymway.planning.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import fr.episen.gymway.planning.event.BookingCreated;
import fr.episen.gymway.planning.event.SessionEmptyAlert;

@Component
public class PlanningEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PlanningEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public PlanningEventPublisher(RabbitTemplate rabbitTemplate,
                                  @Value("${gymway.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingCreated(BookingCreated event) {
        try {
            rabbitTemplate.convertAndSend(exchange, BookingCreated.TYPE, event);
            log.info("booking.created publié : réservation {} sur la séance {}",
                    event.bookingId(), event.sessionId());
        } catch (AmqpException e) {
            log.error("booking.created non publié pour la réservation {}", event.bookingId(), e);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSessionEmptyAlert(SessionEmptyAlert event) {
        try {
            rabbitTemplate.convertAndSend(exchange, SessionEmptyAlert.TYPE, event);
            log.info("session.empty-alert publié pour la séance {}", event.sessionId());
        } catch (AmqpException e) {
            log.error("session.empty-alert non publié pour la séance {}", event.sessionId(), e);
        }
    }
}
