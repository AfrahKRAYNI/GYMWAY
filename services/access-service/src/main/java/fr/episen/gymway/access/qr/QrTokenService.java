package fr.episen.gymway.access.qr;

import fr.episen.gymway.access.domain.QrToken;
import fr.episen.gymway.access.error.ApiException;
import fr.episen.gymway.access.repository.QrTokenRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class QrTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final QrTokenRepository repository;
    private final Clock clock;
    private final Duration ttl;

    public QrTokenService(QrTokenRepository repository, Clock clock,
                          @Value("${gymway.qr.ttl-seconds:300}") long ttlSeconds) {
        this.repository = repository;
        this.clock = clock;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    /** Crée un jeton aléatoire de 32 octets valable 5 minutes pour l'usager. */
    public QrToken issue(UUID userId) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant now = clock.instant();
        return repository.save(new QrToken(token, userId, now, now.plus(ttl)));
    }

    /** Retourne l'usager du jeton. Le jeton n'est pas à usage unique. */
    public UUID verify(String token) {
        QrToken qr = repository.findById(token)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "QR_INVALID", "QR-Code invalide"));
        if (!clock.instant().isBefore(qr.getExpiresAt())) {
            throw new ApiException(HttpStatus.GONE, "QR_EXPIRED", "QR-Code expiré");
        }
        return qr.getUserId();
    }
}