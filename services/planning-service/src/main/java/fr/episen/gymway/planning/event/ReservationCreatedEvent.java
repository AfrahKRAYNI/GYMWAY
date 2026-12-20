package fr.episen.gymway.planning.event;

import java.time.Instant;
import java.util.UUID;

public class ReservationCreatedEvent {

   public UUID bookingId;
    public UUID sessionId;
    public UUID coachId;
    public UUID userId;
    public Instant startAt; 
    public UUID gymId;
    public String title;
    public int bookedCount;
    public int capacity;  
}
