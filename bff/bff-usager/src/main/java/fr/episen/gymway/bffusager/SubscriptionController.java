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
public class SubscriptionController {

    private final RestClient subscriptionService;

    public SubscriptionController(RestClient.Builder builder,
                                  @Value("${gymway.services.subscription}") String subscriptionServiceUrl) {
        this.subscriptionService = builder.clone().baseUrl(subscriptionServiceUrl).build();
    }

    @GetMapping("/plans")
    public ResponseEntity<Object> formules(@RequestParam UUID gymId) {
        return subscriptionService.get()
            .uri("/plans?gymId={g}", gymId)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body((Object) response.getBody().readAllBytes()));
    }

    @GetMapping("/subscriptions/me")
    public ResponseEntity<Object> monAbonnement(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID gymId) {
        String userId = jwt.getSubject();
        return subscriptionService.get()
            .uri("/subscriptions/active?userId={u}&gymId={g}", userId, gymId)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body((Object) response.getBody().readAllBytes()));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<Object> souscrire(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, String> demande) {
        String gymId = demande.get("gymId");
        String planId = demande.get("planId");
        if (gymId == null || planId == null) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("code", "INVALID_REQUEST");
            erreur.put("message", "gymId et planId sont obligatoires");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erreur);
        }

        Map<String, String> corps = new HashMap<>();
        corps.put("userId", jwt.getSubject());
        corps.put("gymId", gymId);
        corps.put("planId", planId);

        return subscriptionService.post()
            .uri("/subscriptions")
            .contentType(MediaType.APPLICATION_JSON)
            .body(corps)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body((Object) response.getBody().readAllBytes()));
    }
}