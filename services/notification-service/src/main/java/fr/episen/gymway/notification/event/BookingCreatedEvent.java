package fr.episen.gymway.notification.event;

import java.time.Instant;
import java.util.UUID;

public record BookingCreatedEvent(
        UUID eventId,
        String type,
        Instant occurredAt,
        UUID bookingId,
        UUID sessionId,
        UUID gymId,
        UUID userId,
        UUID coachId,
        String title,
        Instant start,
        int bookedCount,
        int capacity) {
}
