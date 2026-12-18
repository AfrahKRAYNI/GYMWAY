package fr.episen.gymway.notification.event;

import java.time.Instant;
import java.util.UUID;

public record SessionEmptyAlertEvent(
        UUID eventId,
        String type,
        Instant occurredAt,
        UUID sessionId,
        UUID gymId,
        UUID coachId,
        String title,
        Instant start) {
}
