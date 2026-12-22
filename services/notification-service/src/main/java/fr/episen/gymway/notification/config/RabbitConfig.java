package fr.episen.gymway.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String ROUTING_KEY_BOOKING_CREATED = "booking.created";
    public static final String ROUTING_KEY_SESSION_EMPTY_ALERT = "session.empty-alert";
    public static final String COACH_QUEUE_PREFIX = "notification.coach.";
    private static final int COACH_QUEUE_TTL_MS = 7 * 24 * 60 * 60 * 1000;
    private static final int COACH_QUEUE_MAX_LENGTH = 100;

    // Même déclaration que dans bff-pro, sinon RabbitMQ refuse la file.
    public static Queue coachQueue(String coachId) {
        return QueueBuilder.durable(COACH_QUEUE_PREFIX + coachId)
                .ttl(COACH_QUEUE_TTL_MS)
                .maxLength(COACH_QUEUE_MAX_LENGTH)
                .build();
    }

    @Bean
    public TopicExchange eventsExchange(@Value("${gymway.events.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    public Queue planningQueue(@Value("${gymway.notification.queue}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding bookingCreatedBinding(Queue planningQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(planningQueue).to(eventsExchange).with(ROUTING_KEY_BOOKING_CREATED);
    }

    @Bean
    public Binding sessionEmptyAlertBinding(Queue planningQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(planningQueue).to(eventsExchange).with(ROUTING_KEY_SESSION_EMPTY_ALERT);
    }
}
