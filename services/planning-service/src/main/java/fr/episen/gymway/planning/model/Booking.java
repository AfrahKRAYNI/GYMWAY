package fr.episen.gymway.planning.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


@Entity
@Table(name = "booking", uniqueConstraints = @UniqueConstraint(columnNames = {"sessionId", "userId"}))
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID sessionId;     
    private UUID userId;        

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private Instant createdAt;  

    public Booking() {
    }

    public Booking(UUID sessionId, UUID userId) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.status = BookingStatus.CONFIRMED;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getSessionId() { return sessionId; }
    public UUID getUserId() { return userId; }
    public BookingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}