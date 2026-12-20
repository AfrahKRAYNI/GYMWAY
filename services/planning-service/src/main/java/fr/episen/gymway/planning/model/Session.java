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

@Entity
@Table(name = "session")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)  
    private UUID id;

    private UUID gymId;                 
    @Enumerated(EnumType.STRING)        
    private SessionType type;

    private String title;               
    private UUID coachId;               
    private Instant startAt;            
    private Instant endAt;              
    private int capacity;               
    private int bookedCount = 0;        
    private Instant emptyAlertSentAt;   

    public Session() {
    }

    public Session(UUID gymId, SessionType type, String title, UUID coachId,
                   Instant startAt, Instant endAt, int capacity) {
        this.gymId = gymId;
        this.type = type;
        this.title = title;
        this.coachId = coachId;
        this.startAt = startAt;
        this.endAt = endAt;
        this.capacity = capacity;
    }

    public UUID getId() { return id; }
    public UUID getGymId() { return gymId; }
    public SessionType getType() { return type; }
    public String getTitle() { return title; }
    public UUID getCoachId() { return coachId; }
    public Instant getStartAt() { return startAt; }
    public Instant getEndAt() { return endAt; }
    public int getCapacity() { return capacity; }
    public int getBookedCount() { return bookedCount; }
    public Instant getEmptyAlertSentAt() { return emptyAlertSentAt; }
}