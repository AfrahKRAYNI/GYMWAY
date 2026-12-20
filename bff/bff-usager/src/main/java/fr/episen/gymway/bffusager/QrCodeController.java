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

import java.util.Map;

@RestController
@RequestMapping("/api/usager")
public class QrCodeController {

    private final RestClient accessService;

    public QrCodeController(RestClient.Builder builder, @Value("${gymway.services.access}") String accessServiceUrl) {
        this.accessService = builder.baseUrl(accessServiceUrl).build();
    }

    @GetMapping("/qrcode")
    public ResponseEntity<byte[]> qrCode(@AuthenticationPrincipal Jwt jwt) {
        return accessService.post()
            .uri("/qrcodes")
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("userId", jwt.getSubject()))
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(response.getHeaders().getContentType() != null
                    ? response.getHeaders().getContentType() : MediaType.APPLICATION_JSON)
                .body(response.getBody().readAllBytes()));
    }
}