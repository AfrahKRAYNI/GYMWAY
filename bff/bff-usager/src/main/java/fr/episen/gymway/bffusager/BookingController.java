package fr.episen.gymway.bffusager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/usager")
public class BookingController {

    private final RestClient planningService;
    private final RestClient subscriptionService;

    public BookingController(RestClient.Builder builder,
                             @Value("${gymway.services.planning}") String planningServiceUrl,
                             @Value("${gymway.services.subscription}") String subscriptionServiceUrl) {
        this.planningService = builder.clone().baseUrl(planningServiceUrl).build();
        this.subscriptionService = builder.clone().baseUrl(subscriptionServiceUrl).build();
    }

    @GetMapping("/sessions")
    public ResponseEntity<Object> seances(@RequestParam UUID gymId) {
        return planningService.get()
            .uri("/sessions?gymId={g}", gymId)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body((Object) response.getBody().readAllBytes()));
    }

    @PostMapping("/bookings")
    public ResponseEntity<Object> reserver(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, String> demande) {
        String sessionId = demande.get("sessionId");
        String gymId = demande.get("gymId");
        if (sessionId == null || gymId == null) {
            return erreur(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "sessionId et gymId sont obligatoires");
        }

        String userId = jwt.getSubject();

        int statutAbonnement = subscriptionService.get()
            .uri("/subscriptions/active?userId={u}&gymId={g}", userId, gymId)
            .exchange((request, response) -> response.getStatusCode().value());
        if (statutAbonnement == 404) {
            return erreur(HttpStatus.FORBIDDEN, "NO_ACTIVE_SUBSCRIPTION", "Aucun abonnement actif dans cette salle");
        }
        if (statutAbonnement != 200) {
            return erreur(HttpStatus.SERVICE_UNAVAILABLE, "SUBSCRIPTION_UNAVAILABLE", "Service des abonnements indisponible");
        }

        Map[] seances = planningService.get()
            .uri("/sessions?gymId={g}", gymId)
            .retrieve()
            .body(Map[].class);

                Map seanceChoisie = null;
        if (seances != null) {
            for (Map seance : seances) {
                if (sessionId.equals(seance.get("id"))) {
                    seanceChoisie = seance;
                }
            }
        }
        if (seanceChoisie == null) {
            return erreur(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Seance introuvable dans cette salle");
        }

        String typeSeance = (String) seanceChoisie.get("type");
        int statutCouverture = subscriptionService.get()
            .uri("/subscriptions/active?userId={u}&gymId={g}&service={s}", userId, gymId, typeSeance)
            .exchange((request, response) -> response.getStatusCode().value());
        if (statutCouverture == 404) {
            return erreur(HttpStatus.FORBIDDEN, "SERVICE_NOT_COVERED", "Votre formule ne comprend pas ce type de seance");
        }

        Map<String, String> corps = new HashMap<>();
        corps.put("sessionId", sessionId);
        corps.put("userId", userId);

        return planningService.post()
            .uri("/bookings")
            .contentType(MediaType.APPLICATION_JSON)
            .body(corps)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body((Object) response.getBody().readAllBytes()));
    }

    private ResponseEntity<Object> erreur(HttpStatus statut, String code, String message) {
        Map<String, String> corps = new HashMap<>();
        corps.put("code", code);
        corps.put("message", message);
        return ResponseEntity.status(statut).body(corps);
    }
}