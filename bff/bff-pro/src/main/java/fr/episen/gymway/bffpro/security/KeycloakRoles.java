package fr.episen.gymway.bffpro.security;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Lecture des rôles Keycloak d'un token : ils sont dans le claim realm_access.roles.
 */
public final class KeycloakRoles {

    /** Rôles autorisés sur le portail pro. */
    public static final Set<String> PRO_ROLES = Set.of("coach", "trainer", "physio");

    private KeycloakRoles() {
    }

    public static List<String> realmRoles(Jwt jwt) {
        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess instanceof Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
            return roles.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    public static boolean isPro(Jwt jwt) {
        return realmRoles(jwt).stream().anyMatch(PRO_ROLES::contains);
    }
}
