package fr.episen.gymway.planning.alert;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import fr.episen.gymway.planning.event.SessionEmptyAlert;
import fr.episen.gymway.planning.model.Session;

@Component
public class EmptySessionAlertJob {

    private static final Duration ALERT_WINDOW = Duration.ofHours(2);

    private static final Logger log = LoggerFactory.getLogger(EmptySessionAlertJob.class);

    private final SessionAlertRepository repository;
    private final TransactionOperations transactions;
    private final ApplicationEventPublisher events;

    public EmptySessionAlertJob(SessionAlertRepository repository, TransactionOperations transactions,
                                ApplicationEventPublisher events) {
        this.repository = repository;
        this.transactions = transactions;
        this.events = events;
    }

    @Scheduled(fixedDelayString = "${gymway.alerts.empty-session.interval:PT5M}",
               initialDelayString = "${gymway.alerts.empty-session.initial-delay:PT30S}")
    public void run() {
        Instant now = Instant.now();
        for (Session session : repository.findEmptySessionsStartingBetween(now, now.plus(ALERT_WINDOW))) {
            Boolean alerted = transactions.execute(status -> alert(session, now));
            if (Boolean.TRUE.equals(alerted)) {
                log.info("Séance {} sans inscrit à moins de 2 h : alerte envoyée au coach {}",
                        session.getId(), session.getCoachId());
            }
        }
    }

    private boolean alert(Session session, Instant now) {
        if (repository.markEmptyAlertSent(session.getId(), now) == 0) {
            return false;
        }
        events.publishEvent(new SessionEmptyAlert(
                UUID.randomUUID(),
                SessionEmptyAlert.TYPE,
                now,
                session.getId(),
                session.getGymId(),
                session.getCoachId(),
                session.getTitle(),
                session.getStartAt()));
        return true;
    }
}
