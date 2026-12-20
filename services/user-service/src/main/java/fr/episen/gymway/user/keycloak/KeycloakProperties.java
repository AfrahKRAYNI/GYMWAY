package fr.episen.gymway.user.keycloak;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gymway.keycloak")
public record KeycloakProperties(
    String url,
    String realm,
    String clientId,
    String clientSecret,
    String frontClientId,
    String defaultRole
) {
}
