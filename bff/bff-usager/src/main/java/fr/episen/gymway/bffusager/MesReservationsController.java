package fr.episen.gymway.bffusager;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/usager")
public class MesReservationsController {

    private final RestClient planningService;

    public MesReservationsController(RestClient.Builder builder,
                                     @Value("${gymway.services.planning}") String planningServiceUrl) {
        this.planningService = builder.clone().baseUrl(planningServiceUrl).build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<Object> mesReservations(@AuthenticationPrincipal Jwt jwt) {
        return planningService.get()
            .uri("/bookings?userId={u}", jwt.getSubject())
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body((Object) response.getBody().readAllBytes()));
    }
}
