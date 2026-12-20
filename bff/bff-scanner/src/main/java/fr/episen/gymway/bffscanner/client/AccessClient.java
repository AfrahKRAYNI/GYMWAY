package fr.episen.gymway.bffscanner.client;

import fr.episen.gymway.bffscanner.contract.DenyReason;
import fr.episen.gymway.bffscanner.contract.ScanResult;
import fr.episen.gymway.bffscanner.error.DenyException;
import fr.episen.gymway.bffscanner.error.ServiceUnavailableException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AccessClient {

    public record VerifyRequest(String token) {}
    public record VerifyResponse(UUID userId) {}
    public record PassageRequest(UUID scanId, UUID userId, UUID gymId, String scannerId,
                                 ScanResult result, DenyReason reason, String at) {}

    private final RestClient http;

    public AccessClient(RestClient.Builder builder, @Value("${gymway.services.access}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    /** Retourne le userId du QR-Code ; lève DenyException (QR_INVALID ou QR_EXPIRED) sinon. */
    public UUID verifyQr(String token) {
        try {
            VerifyResponse r = http.post().uri("/qrcodes/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new VerifyRequest(token))
                    .retrieve().body(VerifyResponse.class);
            if (r == null || r.userId() == null) {
                throw new ServiceUnavailableException("access-service", null);
            }
            return r.userId();
        } catch (HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            if (status == 401) throw new DenyException(DenyReason.QR_INVALID);
            if (status == 410) throw new DenyException(DenyReason.QR_EXPIRED);
            throw new ServiceUnavailableException("access-service", e);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("access-service", e);
        }
    }

    public void recordPassage(PassageRequest passage) {
        try {
            http.post().uri("/passages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(passage)
                    .retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("access-service", e);
        }
    }
}