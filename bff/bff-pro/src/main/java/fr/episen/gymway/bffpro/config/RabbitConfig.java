package fr.episen.gymway.bffpro.config;

import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.Base64UrlNamingStrategy;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String ROUTING_KEY_COACH = "notification.coach";

    @Bean
    public TopicExchange eventsExchange(@Value("${gymway.events.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    /**
     * Une file temporaire par instance de bff-pro (exclusive, supprimée à l'arrêt).
     * Avec 2 VM app, chaque instance reçoit toutes les notifications
     * et ne transmet que celles des coachs connectés chez elle.
     */
    @Bean
    public Queue coachNotificationsQueue() {
        return new AnonymousQueue(new Base64UrlNamingStrategy("bff-pro.notifications."));
    }

    @Bean
    public Binding coachNotificationsBinding(Queue coachNotificationsQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(coachNotificationsQueue).to(eventsExchange).with(ROUTING_KEY_COACH);
    }
}
