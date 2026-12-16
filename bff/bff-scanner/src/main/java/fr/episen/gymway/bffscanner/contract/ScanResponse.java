package fr.episen.gymway.bffscanner.contract;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ScanResponse(String requestId, String scannerId, AccessDecision decision,
                           DenyReason reason, SlotType slotType, Instant respondedAt) {

    public static ScanResponse granted(ScanRequest req, SlotType slotType) {
        return new ScanResponse(req.requestId(), req.scannerId(), AccessDecision.GRANTED, null, slotType, Instant.now());
    }

    public static ScanResponse denied(ScanRequest req, DenyReason reason) {
        return new ScanResponse(req.requestId(), req.scannerId(), AccessDecision.DENIED, reason, null, Instant.now());
    }
}