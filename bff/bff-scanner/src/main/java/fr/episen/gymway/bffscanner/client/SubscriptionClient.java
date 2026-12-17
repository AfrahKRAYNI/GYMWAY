package fr.episen.gymway.bffscanner.client;

import fr.episen.gymway.bffscanner.contract.DenyReason;
import fr.episen.gymway.bffscanner.error.DenyException;
import fr.episen.gymway.bffscanner.error.ServiceUnavailableException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class SubscriptionClient {

    private final RestClient http;

    public SubscriptionClient(RestClient.Builder builder, @Value("${gymway.services.subscription}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    /** Ne lève rien si l'usager a un abonnement actif dans la salle, sinon NO_ACTIVE_SUBSCRIPTION. */
    public void requireActive(UUID userId, UUID gymId) {
        try {
            http.get().uri("/subscriptions/active?userId={u}&gymId={g}", userId, gymId)
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new DenyException(DenyReason.NO_ACTIVE_SUBSCRIPTION);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("subscription-service", e);
        }
    }
}