package fr.episen.gymway.bffpro.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.episen.gymway.bffpro.ws.CoachSessionRegistry;
import fr.episen.gymway.bffpro.ws.FakeWebSocketSession;

class CoachNotificationListenerTest {

    private static final String COACH = "11111111-1111-1111-1111-111111111111";

    private final CoachSessionRegistry registry = new CoachSessionRegistry();
    private final CoachNotificationListener listener = new CoachNotificationListener(registry, new ObjectMapper());

    @Test
    void transmetLaNotificationTelleQuelleAuCoach() {
        FakeWebSocketSession session = new FakeWebSocketSession("s1", COACH);
        registry.add(COACH, session);
        String json = "{\"type\":\"notification.coach\",\"coachId\":\"" + COACH
                + "\",\"kind\":\"NEW_BOOKING\",\"message\":\"Nouvelle inscription à Pilates\"}";

        listener.onMessage(message(json));

        assertThat(session.sent()).containsExactly(json);
    }

    @Test
    void coachDeconnecteRemisEnFileSansToucherLesAutres() {
        FakeWebSocketSession autre = new FakeWebSocketSession("s1", "autre-coach");
        registry.add("autre-coach", autre);

        assertThatThrownBy(() -> listener.onMessage(message("{\"coachId\":\"" + COACH + "\",\"kind\":\"EMPTY_SESSION\"}")))
                .isInstanceOf(ImmediateRequeueAmqpException.class);
        assertThat(autre.sent()).isEmpty();
    }

    @Test
    void sansCoachIdIgnoree() {
        FakeWebSocketSession session = new FakeWebSocketSession("s1", COACH);
        registry.add(COACH, session);

        listener.onMessage(message("{\"kind\":\"NEW_BOOKING\"}"));

        assertThat(session.sent()).isEmpty();
    }

    @Test
    void jsonInvalideRejete() {
        assertThatThrownBy(() -> listener.onMessage(message("pas du json")))
                .isInstanceOf(AmqpRejectAndDontRequeueException.class);
    }

    private static Message message(String json) {
        return new Message(json.getBytes(StandardCharsets.UTF_8), new MessageProperties());
    }
}
