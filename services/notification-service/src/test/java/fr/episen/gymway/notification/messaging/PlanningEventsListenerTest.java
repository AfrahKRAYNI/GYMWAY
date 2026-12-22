package fr.episen.gymway.notification.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import fr.episen.gymway.notification.event.CoachNotification;
import fr.episen.gymway.notification.event.NotificationKind;
import fr.episen.gymway.notification.service.CoachNotificationFactory;

class PlanningEventsListenerTest {

    private static final String COACH = "11111111-1111-1111-1111-111111111111";
    private static final String SESSION = "22222222-2222-2222-2222-222222222222";

    private final ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();
    /** Faux publisher : garde les notifications au lieu de les envoyer à RabbitMQ. */
    private final List<CoachNotification> sent = new ArrayList<>();
    private final CoachNotificationPublisher publisher = new CoachNotificationPublisher(null, null, null, "test") {
        @Override
        public void publish(CoachNotification notification) {
            sent.add(notification);
        }
    };
    private final PlanningEventsListener listener =
            new PlanningEventsListener(new CoachNotificationFactory(), publisher, objectMapper);

    @Test
    void bookingCreatedPublieUneNotificationNewBooking() {
        listener.onMessage(message("booking.created", """
                {"eventId":"33333333-3333-3333-3333-333333333333","type":"booking.created",
                 "occurredAt":"2026-12-16T09:00:00Z","bookingId":"44444444-4444-4444-4444-444444444444",
                 "sessionId":"%s","gymId":"55555555-5555-5555-5555-555555555555",
                 "userId":"66666666-6666-6666-6666-666666666666","coachId":"%s",
                 "title":"Pilates","start":"2026-12-17T09:00:00Z","bookedCount":3,"capacity":10}
                """.formatted(SESSION, COACH)));

        assertThat(sent).hasSize(1);
        assertThat(sent.get(0).kind()).isEqualTo(NotificationKind.NEW_BOOKING);
        assertThat(sent.get(0).coachId()).hasToString(COACH);
        assertThat(sent.get(0).sessionId()).hasToString(SESSION);
    }

    @Test
    void sessionEmptyAlertPublieUneNotificationEmptySession() {
        listener.onMessage(message("session.empty-alert", """
                {"eventId":"33333333-3333-3333-3333-333333333333","type":"session.empty-alert",
                 "occurredAt":"2026-12-16T09:00:00Z","sessionId":"%s",
                 "gymId":"55555555-5555-5555-5555-555555555555","coachId":"%s",
                 "title":"Yoga","start":"2026-12-16T11:00:00Z"}
                """.formatted(SESSION, COACH)));

        assertThat(sent).hasSize(1);
        assertThat(sent.get(0).kind()).isEqualTo(NotificationKind.EMPTY_SESSION);
    }

    @Test
    void seanceSansCoachIgnoree() {
        listener.onMessage(message("session.empty-alert", """
                {"sessionId":"%s","coachId":null,"title":"Accès libre","start":"2026-12-16T11:00:00Z"}
                """.formatted(SESSION)));

        assertThat(sent).isEmpty();
    }

    @Test
    void cleInconnueIgnoree() {
        listener.onMessage(message("user.registered", "{}"));

        assertThat(sent).isEmpty();
    }

    @Test
    void jsonInvalideRejeteSansRemiseEnFile() {
        assertThatThrownBy(() -> listener.onMessage(message("booking.created", "pas du json")))
                .isInstanceOf(AmqpRejectAndDontRequeueException.class);
        assertThat(sent).isEmpty();
    }

    private static Message message(String routingKey, String json) {
        MessageProperties properties = new MessageProperties();
        properties.setReceivedRoutingKey(routingKey);
        return new Message(json.getBytes(StandardCharsets.UTF_8), properties);
    }
}
