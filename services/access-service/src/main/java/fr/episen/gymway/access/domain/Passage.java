package fr.episen.gymway.access.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "passage")
public class Passage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Identifiant du scan, créé par le scanner. Unique : un scan reçu deux fois (QoS 1) ne compte qu'une fois. */
    @Column(name = "scan_id", nullable = false, unique = true)
    private UUID scanId;

    /** sub Keycloak ; null si le QR est invalide. */
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "gym_id", nullable = false)
    private UUID gymId;

    @Column(name = "scanner_id", nullable = false)
    private String scannerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScanResult result;

    @Enumerated(EnumType.STRING)
    private DenyReason reason;

    @Column(name = "occurred_at", nullable = false)
    private Instant at;

    protected Passage() {} // requis par JPA

    public Passage(UUID scanId, UUID userId, UUID gymId, String scannerId,
                   ScanResult result, DenyReason reason, Instant at) {
        this.scanId = scanId;
        this.userId = userId;
        this.gymId = gymId;
        this.scannerId = scannerId;
        this.result = result;
        this.reason = reason;
        this.at = at;
    }

    public UUID getId() { return id; }
    public UUID getScanId() { return scanId; }
    public UUID getUserId() { return userId; }
    public UUID getGymId() { return gymId; }
    public String getScannerId() { return scannerId; }
    public ScanResult getResult() { return result; }
    public DenyReason getReason() { return reason; }
    public Instant getAt() { return at; }
}