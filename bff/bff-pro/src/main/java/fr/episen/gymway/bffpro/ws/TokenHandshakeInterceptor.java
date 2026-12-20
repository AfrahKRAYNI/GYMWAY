package fr.episen.gymway.bffpro.ws;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import fr.episen.gymway.bffpro.security.KeycloakRoles;

/**
 * Vérifie le token Keycloak passé dans ?access_token= avant d'ouvrir la WebSocket.
 * Le coachId est le sub du token : il n'est jamais pris dans la requête (décision 2).
 */
@Component
public class TokenHandshakeInterceptor implements HandshakeInterceptor {

    public static final String COACH_ID = "coachId";
    private static final Logger log = LoggerFactory.getLogger(TokenHandshakeInterceptor.class);

    private final JwtDecoder jwtDecoder;

    public TokenHandshakeInterceptor(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = UriComponentsBuilder.fromUri(request.getURI()).build()
                .getQueryParams().getFirst("access_token");
        if (token == null || token.isBlank()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(token);
        } catch (JwtException e) {
            log.info("WebSocket refusée : token invalide ({})", e.getMessage());
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        if (!KeycloakRoles.isPro(jwt)) {
            log.info("WebSocket refusée : {} n'a pas de rôle coach, trainer ou physio", jwt.getSubject());
            response.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }

        attributes.put(COACH_ID, jwt.getSubject());
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}
