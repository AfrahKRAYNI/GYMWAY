package fr.episen.gymway.bffpro.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import fr.episen.gymway.bffpro.ws.NotificationWebSocketHandler;
import fr.episen.gymway.bffpro.ws.TokenHandshakeInterceptor;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    public static final String NOTIFICATIONS_PATH = "/ws/notifications";

    private final NotificationWebSocketHandler handler;
    private final TokenHandshakeInterceptor tokenInterceptor;
    private final String[] allowedOrigins;

    public WebSocketConfig(NotificationWebSocketHandler handler,
                           TokenHandshakeInterceptor tokenInterceptor,
                           @Value("${gymway.ws.allowed-origins}") String[] allowedOrigins) {
        this.handler = handler;
        this.tokenInterceptor = tokenInterceptor;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, NOTIFICATIONS_PATH)
                .addInterceptors(tokenInterceptor)
                .setAllowedOriginPatterns(allowedOrigins);
    }
}
