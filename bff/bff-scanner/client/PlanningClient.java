package fr.episen.gymway.bffscanner.client;

import fr.episen.gymway.bffscanner.contract.DenyReason;
import fr.episen.gymway.bffscanner.error.DenyException;
import fr.episen.gymway.bffscanner.error.ServiceUnavailableException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PlanningClient {

    private final RestClient http;

    public PlanningClient(RestClient.Builder builder, @Value("${gymway.services.planning}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    /** Ne lève rien si une réservation est en cours, sinon NO_CURRENT_BOOKING. La tolérance de 15 min est gérée par planning. */
    public void requireCurrentBooking(UUID userId, UUID gymId, Instant at) {
        try {
            http.get().uri("/bookings/current?userId={u}&gymId={g}&at={at}", userId, gymId, at.toString())
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new DenyException(DenyReason.NO_CURRENT_BOOKING);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("planning-service", e);
        }
    }
}