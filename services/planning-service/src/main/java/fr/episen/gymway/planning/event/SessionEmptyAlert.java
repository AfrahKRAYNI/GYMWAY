package fr.episen.gymway.planning.event;

import java.time.Instant;
import java.util.UUID;

public record SessionEmptyAlert(
        UUID eventId,
        String type,
        Instant occurredAt,
        UUID sessionId,
        UUID gymId,
        UUID coachId,
        String title,
        Instant start) {

    public static final String TYPE = "session.empty-alert";
}
