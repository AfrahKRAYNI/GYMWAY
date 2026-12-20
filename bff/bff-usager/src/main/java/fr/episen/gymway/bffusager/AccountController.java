package fr.episen.gymway.bffusager;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/api/usager")
public class AccountController {

    private final RestClient userService;

    public AccountController(RestClient.Builder builder, @Value("${gymway.services.user}") String userServiceUrl) {
        this.userService = builder.baseUrl(userServiceUrl).build();
    }

    @PostMapping("/public/accounts")
    public ResponseEntity<byte[]> register(@RequestBody Map<String, Object> form) {
        return userService.post()
            .uri("/users")
            .contentType(MediaType.APPLICATION_JSON)
            .body(form)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(contentTypeOf(response.getHeaders()))
                .body(response.getBody().readAllBytes()));
    }

    @GetMapping("/me")
    public ResponseEntity<byte[]> me(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return userService.get()
            .uri("/users/me")
            .header(HttpHeaders.AUTHORIZATION, authorization)
            .exchange((request, response) -> ResponseEntity.status(response.getStatusCode())
                .contentType(contentTypeOf(response.getHeaders()))
                .body(response.getBody().readAllBytes()));
    }

    private static MediaType contentTypeOf(HttpHeaders headers) {
        MediaType type = headers.getContentType();
        return type != null ? type : MediaType.APPLICATION_JSON;
    }
}
