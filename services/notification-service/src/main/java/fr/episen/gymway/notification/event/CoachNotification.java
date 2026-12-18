package fr.episen.gymway.notification.event;

import java.time.Instant;
import java.util.UUID;

public record CoachNotification(
        UUID eventId,
        String type,
        Instant occurredAt,
        UUID coachId,
        NotificationKind kind,
        String title,
        String message,
        UUID sessionId,
        Instant start) {

    public static final String TYPE = "notification.coach";
}
