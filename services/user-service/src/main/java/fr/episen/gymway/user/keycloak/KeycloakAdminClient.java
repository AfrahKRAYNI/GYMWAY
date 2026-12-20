package fr.episen.gymway.user.keycloak;

import fr.episen.gymway.user.account.EmailAlreadyUsedException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Component
public class KeycloakAdminClient {

    private final RestClient http;
    private final KeycloakProperties props;

    public KeycloakAdminClient(RestClient.Builder builder, KeycloakProperties props) {
        this.http = builder.baseUrl(props.url()).build();
        this.props = props;
    }

    public String createUser(String email, String firstName, String lastName, String password) {
        Map<String, Object> user = Map.of(
            "username", email,
            "email", email,
            "firstName", firstName,
            "lastName", lastName,
            "enabled", true,
            "emailVerified", true,
            "credentials", List.of(Map.of("type", "password", "value", password, "temporary", false))
        );
        try {
            ResponseEntity<Void> response = http.post()
                .uri("/admin/realms/{realm}/users", props.realm())
                .headers(h -> h.setBearerAuth(serviceAccountToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(user)
                .retrieve()
                .toBodilessEntity();
            URI location = response.getHeaders().getLocation();
            if (location == null) {
                throw new IllegalStateException("Keycloak n'a pas renvoyé l'identifiant du nouvel utilisateur");
            }
            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);
        } catch (HttpClientErrorException.Conflict e) {
            throw new EmailAlreadyUsedException(email);
        }
    }

    public void assignRealmRole(String userId, String roleName) {
        String token = serviceAccountToken();
        Map<?, ?> role = http.get()
            .uri("/admin/realms/{realm}/roles/{role}", props.realm(), roleName)
            .headers(h -> h.setBearerAuth(token))
            .retrieve()
            .body(Map.class);
        http.post()
            .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", props.realm(), userId)
            .headers(h -> h.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON)
            .body(List.of(role))
            .retrieve()
            .toBodilessEntity();
    }

    public void deleteUser(String userId) {
        http.delete()
            .uri("/admin/realms/{realm}/users/{id}", props.realm(), userId)
            .headers(h -> h.setBearerAuth(serviceAccountToken()))
            .retrieve()
            .toBodilessEntity();
    }

    public TokenResponse login(String email, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", props.frontClientId());
        form.add("username", email);
        form.add("password", password);
        form.add("scope", "openid");
        return requestToken(form);
    }

    private String serviceAccountToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", props.clientId());
        form.add("client_secret", props.clientSecret());
        return requestToken(form).accessToken();
    }

    private TokenResponse requestToken(MultiValueMap<String, String> form) {
        return http.post()
            .uri("/realms/{realm}/protocol/openid-connect/token", props.realm())
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(form)
            .retrieve()
            .body(TokenResponse.class);
    }
}
