package fr.episen.gymway.notification.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.stereotype.Component;

import fr.episen.gymway.notification.event.BookingCreatedEvent;
import fr.episen.gymway.notification.event.CoachNotification;
import fr.episen.gymway.notification.event.NotificationKind;
import fr.episen.gymway.notification.event.SessionEmptyAlertEvent;

@Component
public class CoachNotificationFactory {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM 'à' HH'h'mm");

    private final Clock clock;

    public CoachNotificationFactory() {
        this(Clock.systemUTC());
    }

    CoachNotificationFactory(Clock clock) {
        this.clock = clock;
    }

    public CoachNotification newBooking(BookingCreatedEvent event) {
        int remaining = Math.max(event.capacity() - event.bookedCount(), 0);
        String message = "Nouvelle inscription à " + title(event.title())
                + " du " + formatStart(event.start())
                + " (" + remaining + (remaining > 1 ? " places restantes)" : " place restante)");

        return build(event.coachId(), NotificationKind.NEW_BOOKING, event.title(), message,
                event.sessionId(), event.start());
    }

    public CoachNotification emptySession(SessionEmptyAlertEvent event) {
        String message = "Personne n'est inscrit à " + title(event.title())
                + " du " + formatStart(event.start())
                + " (début dans moins de 2 h)";

        return build(event.coachId(), NotificationKind.EMPTY_SESSION, event.title(), message,
                event.sessionId(), event.start());
    }

    private CoachNotification build(UUID coachId, NotificationKind kind, String title, String message,
                                    UUID sessionId, Instant start) {
        return new CoachNotification(
                UUID.randomUUID(),
                CoachNotification.TYPE,
                Instant.now(clock),
                coachId,
                kind,
                title,
                message,
                sessionId,
                start);
    }

    private static String title(String title) {
        return (title == null || title.isBlank()) ? "la séance" : title;
    }

    private static String formatStart(Instant start) {
        return start == null ? "?" : DATE_FORMAT.format(start.atZone(PARIS));
    }
}
