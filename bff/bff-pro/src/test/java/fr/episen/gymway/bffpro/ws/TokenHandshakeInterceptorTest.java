package fr.episen.gymway.bffpro.ws;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class TokenHandshakeInterceptorTest {

    /** Faux décodeur : "token-coach" et "token-membre" sont valides, le reste est refusé. */
    private final JwtDecoder decoder = token -> switch (token) {
        case "token-coach" -> jwt("coach-123", List.of("user", "coach"));
        case "token-membre" -> jwt("membre-456", List.of("user", "subscriber"));
        default -> throw new BadJwtException("signature invalide");
    };

    private final TokenHandshakeInterceptor interceptor = new TokenHandshakeInterceptor(decoder);

    @Test
    void coachAccepteEtIdentifieParLeSub() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        Map<String, Object> attributes = new HashMap<>();

        boolean accepted = handshake("access_token=token-coach", response, attributes);

        assertThat(accepted).isTrue();
        assertThat(attributes).containsEntry(TokenHandshakeInterceptor.COACH_ID, "coach-123");
    }

    @Test
    void sansTokenRefuse401() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThat(handshake(null, response, new HashMap<>())).isFalse();
        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void tokenInvalideRefuse401() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThat(handshake("access_token=faux", response, new HashMap<>())).isFalse();
        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void membreSansRoleProRefuse403() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThat(handshake("access_token=token-membre", response, new HashMap<>())).isFalse();
        assertThat(response.getStatus()).isEqualTo(403);
    }

    private boolean handshake(String query, MockHttpServletResponse servletResponse, Map<String, Object> attributes) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/ws/notifications");
        request.setQueryString(query);
        ServletServerHttpResponse response = new ServletServerHttpResponse(servletResponse);
        boolean result = interceptor.beforeHandshake(new ServletServerHttpRequest(request), response, null, attributes);
        try {
            response.flush();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }

    private static Jwt jwt(String sub, List<String> roles) {
        return Jwt.withTokenValue("t")
                .header("alg", "none")
                .subject(sub)
                .claim("realm_access", Map.of("roles", roles))
                .build();
    }
}
