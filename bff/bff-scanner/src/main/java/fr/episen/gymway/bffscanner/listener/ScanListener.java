package fr.episen.gymway.bffscanner.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.episen.gymway.bffscanner.config.RabbitConfig;
import fr.episen.gymway.bffscanner.contract.ScanRequest;
import fr.episen.gymway.bffscanner.contract.ScanResponse;
import fr.episen.gymway.bffscanner.service.ScanService;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ScanListener {

    private static final Logger log = LoggerFactory.getLogger(ScanListener.class);

    private final ObjectMapper mapper;
    private final ScanService service;
    private final RabbitTemplate rabbit;

    public ScanListener(ObjectMapper mapper, ScanService service, RabbitTemplate rabbit) {
        this.mapper = mapper;
        this.service = service;
        this.rabbit = rabbit;
    }

    @RabbitListener(queues = RabbitConfig.SCANS_QUEUE)
    public void onScan(Message message) {
        // Clé reçue : gymway.scan.{gymId}.{scannerId}.requete
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String[] key = routingKey.split("\\.");
        if (key.length != 5) {
            log.warn("Clé de routage inattendue : {}", routingKey);
            return;
        }
        try {
            UUID gymId = UUID.fromString(key[2]);
            String scannerId = key[3];
            ScanRequest request = mapper.readValue(message.getBody(), ScanRequest.class);

            ScanResponse response = service.handle(gymId, scannerId, request);

            Message reply = MessageBuilder.withBody(mapper.writeValueAsBytes(response))
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON).build();
            rabbit.send(RabbitConfig.EXCHANGE, "gymway.scan." + key[2] + "." + scannerId + ".reponse", reply);
        } catch (IllegalArgumentException | IOException e) {
            log.warn("Scan ignoré (message invalide) : {}", e.getMessage());
        }
    }
}