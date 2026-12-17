package fr.episen.gymway.access.qr;

import static org.junit.jupiter.api.Assertions.*;

import fr.episen.gymway.access.domain.QrToken;
import fr.episen.gymway.access.error.ApiException;
import fr.episen.gymway.access.repository.QrTokenRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class QrTokenServiceTest {

    private static final Instant T0 = Instant.parse("2026-12-17T10:00:00Z");

    @Autowired
    private QrTokenRepository repository;

    private QrTokenService at(Instant now) {
        return new QrTokenService(repository, Clock.fixed(now, ZoneOffset.UTC), 300);
    }

    @Test
    void issuedTokenIs32RandomBytesInBase64Url() {
        QrToken qr = at(T0).issue(UUID.randomUUID());
        assertEquals(43, qr.getToken().length());
        assertEquals(T0.plusSeconds(300), qr.getExpiresAt());
    }

    @Test
    void validTokenReturnsUserId() {
        UUID user = UUID.randomUUID();
        String token = at(T0).issue(user).getToken();
        assertEquals(user, at(T0.plusSeconds(299)).verify(token));
    }

    @Test
    void tokenCanBeScannedTwiceInsideTheWindow() {
        UUID user = UUID.randomUUID();
        String token = at(T0).issue(user).getToken();
        assertEquals(user, at(T0.plusSeconds(10)).verify(token));
        assertEquals(user, at(T0.plusSeconds(20)).verify(token));
    }

    @Test
    void expiredTokenIsRejectedWithQrExpired() {
        String token = at(T0).issue(UUID.randomUUID()).getToken();
        ApiException ex = assertThrows(ApiException.class, () -> at(T0.plusSeconds(300)).verify(token));
        assertEquals("QR_EXPIRED", ex.getCode());
    }

    @Test
    void unknownTokenIsRejectedWithQrInvalid() {
        ApiException ex = assertThrows(ApiException.class, () -> at(T0).verify("n-importe-quoi"));
        assertEquals("QR_INVALID", ex.getCode());
    }
}