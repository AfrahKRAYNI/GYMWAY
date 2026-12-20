package fr.episen.gymway.user.account;

import fr.episen.gymway.user.account.AccountDtos.RegisterRequest;
import fr.episen.gymway.user.account.AccountDtos.RegisterResponse;
import fr.episen.gymway.user.keycloak.KeycloakAdminClient;
import fr.episen.gymway.user.keycloak.KeycloakProperties;
import fr.episen.gymway.user.keycloak.TokenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountServiceTest {

    private static final String KC_ID = "3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90";

    private KeycloakAdminClient keycloak;
    private UserProfileRepository profiles;
    private UserEventPublisher events;
    private AccountService service;

    private final RegisterRequest request =
        new RegisterRequest("Olivier", "Martin", "Olivier.Martin@Example.com", "motdepasse");

    @BeforeEach
    void setUp() {
        keycloak = mock(KeycloakAdminClient.class);
        profiles = mock(UserProfileRepository.class);
        events = mock(UserEventPublisher.class);
        KeycloakProperties props = new KeycloakProperties("http://kc", "gymway", "user-service", "secret",
            "gymway-front", "user");
        service = new AccountService(keycloak, profiles, events, props);
    }

    @Test
    void enrole_dans_keycloak_puis_cree_le_profil_avec_le_sub_comme_identifiant() {
        when(keycloak.createUser(anyString(), anyString(), anyString(), anyString())).thenReturn(KC_ID);
        when(profiles.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(keycloak.login(anyString(), anyString())).thenReturn(new TokenResponse("access", "refresh", 900, "Bearer"));

        RegisterResponse response = service.register(request);

        verify(keycloak).createUser("olivier.martin@example.com", "Olivier", "Martin", "motdepasse");
        verify(keycloak).assignRealmRole(KC_ID, "user");
        verify(events).publishUserRegistered(any());
        assertThat(response.profile().userId()).isEqualTo(UUID.fromString(KC_ID));
        assertThat(response.profile().email()).isEqualTo("olivier.martin@example.com");
        assertThat(response.tokens().accessToken()).isEqualTo("access");
    }

    @Test
    void supprime_le_compte_keycloak_si_la_creation_du_profil_echoue() {
        when(keycloak.createUser(anyString(), anyString(), anyString(), anyString())).thenReturn(KC_ID);
        when(profiles.save(any())).thenThrow(new RuntimeException("base indisponible"));

        assertThatThrownBy(() -> service.register(request)).isInstanceOf(AccountCreationException.class);

        verify(keycloak).deleteUser(KC_ID);
        verify(events, never()).publishUserRegistered(any());
    }

    @Test
    void refuse_un_email_deja_utilise_sans_appeler_keycloak() {
        when(profiles.existsByEmail("olivier.martin@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(request)).isInstanceOf(EmailAlreadyUsedException.class);

        verify(keycloak, never()).createUser(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void le_compte_reste_cree_si_la_connexion_automatique_echoue() {
        when(keycloak.createUser(anyString(), anyString(), anyString(), anyString())).thenReturn(KC_ID);
        when(profiles.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(keycloak.login(anyString(), anyString())).thenThrow(new RuntimeException("keycloak lent"));

        RegisterResponse response = service.register(request);

        assertThat(response.profile()).isNotNull();
        assertThat(response.tokens()).isNull();
        verify(keycloak, never()).deleteUser(anyString());
    }
}
