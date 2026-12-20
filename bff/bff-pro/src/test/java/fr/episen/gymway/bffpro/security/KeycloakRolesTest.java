package fr.episen.gymway.bffpro.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakRolesTest {

    @Test
    void lesTroisRolesProSontAcceptes() {
        assertThat(KeycloakRoles.isPro(jwt(List.of("coach")))).isTrue();
        assertThat(KeycloakRoles.isPro(jwt(List.of("trainer")))).isTrue();
        assertThat(KeycloakRoles.isPro(jwt(List.of("physio")))).isTrue();
    }

    @Test
    void unMembreOuUnManagerNeSontPasPro() {
        assertThat(KeycloakRoles.isPro(jwt(List.of("user", "subscriber")))).isFalse();
        assertThat(KeycloakRoles.isPro(jwt(List.of("manager")))).isFalse();
    }

    @Test
    void tokenSansRealmAccess() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("x").build();
        assertThat(KeycloakRoles.realmRoles(jwt)).isEmpty();
        assertThat(KeycloakRoles.isPro(jwt)).isFalse();
    }

    private static Jwt jwt(List<String> roles) {
        return Jwt.withTokenValue("t").header("alg", "none").subject("x")
                .claim("realm_access", Map.of("roles", roles)).build();
    }
}
