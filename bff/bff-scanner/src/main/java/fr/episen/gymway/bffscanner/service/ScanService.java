package fr.episen.gymway.bffscanner.service;

import fr.episen.gymway.bffscanner.client.AccessClient;
import fr.episen.gymway.bffscanner.client.AccessClient.PassageRequest;
import fr.episen.gymway.bffscanner.client.PlanningClient;
import fr.episen.gymway.bffscanner.client.SubscriptionClient;
import fr.episen.gymway.bffscanner.contract.ScanRequest;
import fr.episen.gymway.bffscanner.contract.ScanResponse;
import fr.episen.gymway.bffscanner.error.DenyException;
import fr.episen.gymway.bffscanner.error.ServiceUnavailableException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ScanService {

    private static final Logger log = LoggerFactory.getLogger(ScanService.class);

    private final AccessClient access;
    private final SubscriptionClient subscriptions;
    private final PlanningClient planning;
    private final Clock clock;

    public ScanService(AccessClient access, SubscriptionClient subscriptions,
                       PlanningClient planning, Clock clock) {
        this.access = access;
        this.subscriptions = subscriptions;
        this.planning = planning;
        this.clock = clock;
    }

    /** Étapes du contrat, avec arrêt au premier refus. Lève IllegalArgumentException si scanId n'est pas un UUID. */
    public ScanResponse handle(UUID gymId, String scannerId, ScanRequest req) {
        UUID scanId = UUID.fromString(req.scanId());
        Instant now = clock.instant();
        UUID userId = null;
        ScanResponse response;

        try {
            userId = access.verifyQr(req.token());               // 1. identité
            subscriptions.requireActive(userId, gymId);          // 2. abonnement
            planning.requireCurrentBooking(userId, gymId, now);  // 3. réservation
            response = ScanResponse.granted(req.scanId());
        } catch (DenyException e) {
            response = ScanResponse.denied(req.scanId(), e.getReason());
        } catch (ServiceUnavailableException e) {
            log.warn("Scan {} refusé : {}", scanId, e.getMessage());
            response = ScanResponse.denied(req.scanId(), null);  // pas de motif prévu au contrat
        }

        try {                                                    // 4. trace, autorisé ou non
            access.recordPassage(new PassageRequest(scanId, userId, gymId, scannerId,
                    response.result(), response.reason(), now.toString()));
        } catch (ServiceUnavailableException e) {
            log.warn("Passage {} non journalisé : {}", scanId, e.getMessage());
        }
        return response;
    }
}