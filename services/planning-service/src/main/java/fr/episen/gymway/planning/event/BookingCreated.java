package fr.episen.gymway.planning.event;

import java.time.Instant;
import java.util.UUID;

public record BookingCreated(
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

    public static final String TYPE = "booking.created";
}
