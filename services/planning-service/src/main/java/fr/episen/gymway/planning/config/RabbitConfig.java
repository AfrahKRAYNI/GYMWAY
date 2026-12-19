package fr.episen.gymway.planning.config;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitConfig {

    public static final String ROUTING_KEY_RESERVATION = "reservation.created";

    
    @Bean
    public TopicExchange eventsExchange(@Value("${gymway.events.exchange}") String nom) {
        return new TopicExchange(nom, true, false);
    }

    
       @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
