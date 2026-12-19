package fr.episen.gymway.user.account;

import fr.episen.gymway.user.account.AccountDtos.RegisterRequest;
import fr.episen.gymway.user.account.AccountDtos.RegisterResponse;
import fr.episen.gymway.user.account.AccountDtos.UserProfileDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final AccountService accountService;
    private final UserProfileRepository profiles;

    public UserController(AccountService accountService, UserProfileRepository profiles) {
        this.accountService = accountService;
        this.profiles = profiles;
    }

    @PostMapping
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.register(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> me(@AuthenticationPrincipal Jwt jwt) {
        return profiles.findById(UUID.fromString(jwt.getSubject()))
            .map(UserProfileDto::from)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
