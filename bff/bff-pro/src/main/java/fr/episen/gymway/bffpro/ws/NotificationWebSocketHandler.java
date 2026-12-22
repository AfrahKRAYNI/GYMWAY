package fr.episen.gymway.bffpro.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import fr.episen.gymway.bffpro.messaging.CoachInbox;

/**
 * WebSocket /ws/notifications : le serveur pousse, le navigateur ne fait qu'écouter.
 */
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final CoachSessionRegistry registry;
    private final CoachInbox inbox;

    public NotificationWebSocketHandler(CoachSessionRegistry registry, CoachInbox inbox) {
        this.registry = registry;
        this.inbox = inbox;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String coachId = coachId(session);
        registry.add(coachId, session);
        inbox.open(coachId);
        log.info("Coach {} connecté ({} connexion(s))", coachId, registry.connectionCount(coachId));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String coachId = coachId(session);
        registry.remove(coachId, session);
        inbox.closeIfUnused(coachId);
        log.info("Coach {} déconnecté ({})", coachId, status);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Rien à faire : le canal ne sert qu'à recevoir des notifications.
    }

    private static String coachId(WebSocketSession session) {
        return (String) session.getAttributes().get(TokenHandshakeInterceptor.COACH_ID);
    }
}
