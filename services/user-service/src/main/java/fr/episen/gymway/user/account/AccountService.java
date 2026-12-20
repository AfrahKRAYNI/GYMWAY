package fr.episen.gymway.user.account;

import fr.episen.gymway.user.account.AccountDtos.RegisterRequest;
import fr.episen.gymway.user.account.AccountDtos.RegisterResponse;
import fr.episen.gymway.user.account.AccountDtos.UserProfileDto;
import fr.episen.gymway.user.keycloak.KeycloakAdminClient;
import fr.episen.gymway.user.keycloak.KeycloakProperties;
import fr.episen.gymway.user.keycloak.TokenResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final KeycloakAdminClient keycloak;
    private final UserProfileRepository profiles;
    private final UserEventPublisher events;
    private final String defaultRole;

    public AccountService(KeycloakAdminClient keycloak, UserProfileRepository profiles,
                          UserEventPublisher events, KeycloakProperties keycloakProperties) {
        this.keycloak = keycloak;
        this.profiles = profiles;
        this.events = events;
        this.defaultRole = keycloakProperties.defaultRole();
    }

    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String firstName = request.firstName().trim();
        String lastName = request.lastName().trim();
        if (profiles.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        String keycloakId = keycloak.createUser(email, firstName, lastName, request.password());

        UserProfile profile;
        try {
            keycloak.assignRealmRole(keycloakId, defaultRole);
            profile = profiles.save(new UserProfile(UUID.fromString(keycloakId), firstName, lastName, email));
        } catch (RuntimeException e) {
            log.warn("Échec de la création du profil pour {} : suppression du compte Keycloak {}", email, keycloakId, e);
            compensate(keycloakId);
            throw new AccountCreationException("La création du compte a échoué, veuillez réessayer", e);
        }

        events.publishUserRegistered(profile);
        return new RegisterResponse(UserProfileDto.from(profile), loginQuietly(email, request.password()));
    }

    private void compensate(String keycloakId) {
        try {
            keycloak.deleteUser(keycloakId);
        } catch (RuntimeException e) {
            log.error("Compensation échouée : le compte Keycloak {} doit être supprimé à la main", keycloakId, e);
        }
    }

    private TokenResponse loginQuietly(String email, String password) {
        try {
            return keycloak.login(email, password);
        } catch (RuntimeException e) {
            log.warn("Compte créé mais connexion automatique impossible pour {}", email, e);
            return null;
        }
    }
}
