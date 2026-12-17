package fr.episen.gymway.access.web;

import fr.episen.gymway.access.domain.QrToken;
import fr.episen.gymway.access.qr.QrTokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/qrcodes")
public class QrCodeController {

    public record IssueRequest(@NotNull UUID userId) {}
    public record IssueResponse(String token, Instant expiresAt) {}
    public record VerifyRequest(@NotBlank String token) {}
    public record VerifyResponse(UUID userId) {}

    private final QrTokenService service;

    public QrCodeController(QrTokenService service) {
        this.service = service;
    }

    // Appelé par bff-usager : le userId vient du token Keycloak, jamais du navigateur.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IssueResponse issue(@Valid @RequestBody IssueRequest body) {
        QrToken qr = service.issue(body.userId());
        return new IssueResponse(qr.getToken(), qr.getExpiresAt());
    }

    // Appelé par bff-scanner
    @PostMapping("/verify")
    public VerifyResponse verify(@Valid @RequestBody VerifyRequest body) {
        return new VerifyResponse(service.verify(body.token()));
    }
}