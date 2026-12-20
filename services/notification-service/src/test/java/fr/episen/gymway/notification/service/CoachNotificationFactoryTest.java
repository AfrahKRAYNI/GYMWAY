package fr.episen.gymway.notification.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.episen.gymway.notification.event.BookingCreatedEvent;
import fr.episen.gymway.notification.event.CoachNotification;
import fr.episen.gymway.notification.event.NotificationKind;
import fr.episen.gymway.notification.event.SessionEmptyAlertEvent;

class CoachNotificationFactoryTest {

    private final Instant now = Instant.parse("2026-12-16T09:00:00Z");
    private final CoachNotificationFactory factory =
            new CoachNotificationFactory(Clock.fixed(now, ZoneOffset.UTC));

    private final UUID sessionId = UUID.randomUUID();
    private final UUID coachId = UUID.randomUUID();

    @Test
    void newBookingAfficheLHeureDeParisEtLesPlacesRestantes() {
        BookingCreatedEvent event = new BookingCreatedEvent(
                UUID.randomUUID(), "booking.created", now,
                UUID.randomUUID(), sessionId, UUID.randomUUID(), UUID.randomUUID(), coachId,
                "Pilates", Instant.parse("2026-12-17T09:00:00Z"), 3, 10);

        CoachNotification notification = factory.newBooking(event);

        assertThat(notification.kind()).isEqualTo(NotificationKind.NEW_BOOKING);
        assertThat(notification.coachId()).isEqualTo(coachId);
        assertThat(notification.sessionId()).isEqualTo(sessionId);
        assertThat(notification.title()).isEqualTo("Pilates");
        assertThat(notification.start()).isEqualTo(Instant.parse("2026-12-17T09:00:00Z"));
        assertThat(notification.message())
                .isEqualTo("Nouvelle inscription à Pilates du 17/12 à 10h00 (7 places restantes)");
    }

    @Test
    void newBookingAuSingulierQuandIlResteUnePlace() {
        BookingCreatedEvent event = new BookingCreatedEvent(
                UUID.randomUUID(), "booking.created", now,
                UUID.randomUUID(), sessionId, UUID.randomUUID(), UUID.randomUUID(), coachId,
                "Yoga", Instant.parse("2026-07-01T16:30:00Z"), 9, 10);

        // en été, Paris = UTC+2
        assertThat(factory.newBooking(event).message())
                .isEqualTo("Nouvelle inscription à Yoga du 01/07 à 18h30 (1 place restante)");
    }

    @Test
    void emptySessionDonneUneAlerte() {
        SessionEmptyAlertEvent event = new SessionEmptyAlertEvent(
                UUID.randomUUID(), "session.empty-alert", now,
                sessionId, UUID.randomUUID(), coachId,
                "Yoga", Instant.parse("2026-12-16T11:00:00Z"));

        CoachNotification notification = factory.emptySession(event);

        assertThat(notification.kind()).isEqualTo(NotificationKind.EMPTY_SESSION);
        assertThat(notification.coachId()).isEqualTo(coachId);
        assertThat(notification.message())
                .isEqualTo("Personne n'est inscrit à Yoga du 16/12 à 12h00 (début dans moins de 2 h)");
    }

    @Test
    void champsCommunsRemplis() {
        SessionEmptyAlertEvent event = new SessionEmptyAlertEvent(
                UUID.randomUUID(), "session.empty-alert", now,
                sessionId, UUID.randomUUID(), coachId, null, Instant.parse("2026-12-16T11:00:00Z"));

        CoachNotification notification = factory.emptySession(event);

        assertThat(notification.eventId()).isNotNull().isNotEqualTo(event.eventId());
        assertThat(notification.type()).isEqualTo("notification.coach");
        assertThat(notification.occurredAt()).isEqualTo(now);
        assertThat(notification.message()).startsWith("Personne n'est inscrit à la séance du");
    }
}
