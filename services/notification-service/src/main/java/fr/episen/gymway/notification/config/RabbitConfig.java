package fr.episen.gymway.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitConfig {

    public static final String ROUTING_KEY_BOOKING_CREATED = "booking.created";
    public static final String ROUTING_KEY_SESSION_EMPTY_ALERT = "session.empty-alert";
    public static final String ROUTING_KEY_COACH = "notification.coach";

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

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
