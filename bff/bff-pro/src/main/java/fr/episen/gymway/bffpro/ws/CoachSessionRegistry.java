package fr.episen.gymway.bffpro.ws;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

/**
 * Les WebSocket ouvertes, rangées par coach. Un coach peut avoir plusieurs onglets ouverts.
 */
@Component
public class CoachSessionRegistry {

    private static final Logger log = LoggerFactory.getLogger(CoachSessionRegistry.class);
    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT = 512 * 1024;

    private final Map<String, Map<String, WebSocketSession>> sessionsByCoach = new ConcurrentHashMap<>();

    public void add(String coachId, WebSocketSession session) {
        // Le décorateur rend l'envoi sûr quand plusieurs messages partent en même temps.
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT);
        sessionsByCoach.computeIfAbsent(coachId, id -> new ConcurrentHashMap<>()).put(session.getId(), safe);
    }

    public void remove(String coachId, WebSocketSession session) {
        sessionsByCoach.computeIfPresent(coachId, (id, sessions) -> {
            sessions.remove(session.getId());
            return sessions.isEmpty() ? null : sessions;
        });
    }

    /** Envoie le texte à toutes les connexions du coach. Retourne le nombre de connexions atteintes. */
    public int sendTo(String coachId, String payload) {
        Map<String, WebSocketSession> sessions = sessionsByCoach.get(coachId);
        if (sessions == null) {
            return 0;
        }
        int sent = 0;
        for (WebSocketSession session : sessions.values()) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(payload));
                    sent++;
                }
            } catch (IOException | IllegalStateException e) {
                log.warn("Envoi impossible à la connexion {} du coach {}", session.getId(), coachId, e);
            }
        }
        return sent;
    }

    public int connectionCount(String coachId) {
        Map<String, WebSocketSession> sessions = sessionsByCoach.get(coachId);
        return sessions == null ? 0 : sessions.size();
    }
}
