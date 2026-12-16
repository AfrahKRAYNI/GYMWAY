package fr.episen.gymway.access.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "access_log")
public class AccessLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "request_id", nullable = false, unique = true)
    private String requestId;

    @Column(name = "scanner_id", nullable = false)
    private String scannerId;

    /** Null si le QR est invalide. Type à confirmer avec user-service. */
    @Column(name = "user_id")
    private String userId;

    /** Salle du scanner. Type à confirmer avec gym-service. */
    @Column(name = "gym_id")
    private String gymId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessDecision decision;

    @Enumerated(EnumType.STRING)
    private DenyReason reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot_type")
    private SlotType slotType;

    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    @Column(name = "decided_at", nullable = false)
    private Instant decidedAt;

    protected AccessLog() {} // requis par JPA

    public AccessLog(String requestId, String scannerId, String userId, String gymId,
                     AccessDecision decision, DenyReason reason, SlotType slotType,
                     Instant scannedAt, Instant decidedAt) {
        this.requestId = requestId;
        this.scannerId = scannerId;
        this.userId = userId;
        this.gymId = gymId;
        this.decision = decision;
        this.reason = reason;
        this.slotType = slotType;
        this.scannedAt = scannedAt;
        this.decidedAt = decidedAt;
    }

    public UUID getId() { return id; }
    public String getRequestId() { return requestId; }
    public String getScannerId() { return scannerId; }
    public String getUserId() { return userId; }
    public String getGymId() { return gymId; }
    public AccessDecision getDecision() { return decision; }
    public DenyReason getReason() { return reason; }
    public SlotType getSlotType() { return slotType; }
    public Instant getScannedAt() { return scannedAt; }
    public Instant getDecidedAt() { return decidedAt; }
}