package fr.episen.gymway.user.account;

import fr.episen.gymway.user.keycloak.TokenResponse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class AccountDtos {

    private AccountDtos() {
    }

    public record RegisterRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 128) String password
    ) {
    }

    public record UserProfileDto(
        UUID userId,
        String firstName,
        String lastName,
        String email,
        Instant createdAt
    ) {
        public static UserProfileDto from(UserProfile p) {
            return new UserProfileDto(p.getId(), p.getFirstName(), p.getLastName(), p.getEmail(), p.getCreatedAt());
        }
    }

    public record RegisterResponse(UserProfileDto profile, TokenResponse tokens) {
    }

    public record ApiError(String code, String message) {
    }
}
