package fr.episen.gymway.bffscanner.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    /** Exchange par défaut du plugin MQTT : il existe déjà, on ne le redéclare pas. */
    public static final String EXCHANGE = "amq.topic";
    public static final String SCANS_QUEUE = "bff-scanner.scans";

    @Bean
    Queue scansQueue() {
        return QueueBuilder.durable(SCANS_QUEUE).build();
    }

    // MQTT gymway/scan/{gymId}/{scannerId}/requete devient gymway.scan.{gymId}.{scannerId}.requete
    @Bean
    Binding scansBinding(Queue scansQueue) {
        return BindingBuilder.bind(scansQueue).to(new TopicExchange(EXCHANGE)).with("gymway.scan.*.*.requete");
    }
}