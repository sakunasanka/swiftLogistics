package com.swiftlogic.esb.Orchestrator;

import com.swiftlogic.esb.Flows.IntegrationFlowServices;
import com.swiftlogic.esb.Models.IntegrationMessage;
import com.swiftlogic.esb.Models.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MessageOrchestrator {

    private final IntegrationFlowServices integrationFlowServices;

    /**
     * Listens for new order messages on the 'new-order' topic.
     * @param message The incoming IntegrationMessage containing the Order payload.
     */
    @KafkaListener(topics = "new-order", groupId = "order-group", containerFactory = "kafkaListenerContainerFactory")
    public void processNewOrder(IntegrationMessage<Order> message) {
        log.info("Received new order message from Kafka: {}", message.getCorrelationId());
        try {
            // Wrap the IntegrationMessage in a Spring Message and call the integration flow
            org.springframework.messaging.Message<IntegrationMessage<Order>> springMessage =
                    MessageBuilder.withPayload(message)
                            .setHeader("correlationId", message.getCorrelationId())
                            .build();
            integrationFlowServices.processNewOrder(springMessage);
        } catch (Exception e) {
            log.error("Failed to process new order message: {}", message.getCorrelationId(), e);
            // Here you could handle dead-letter queue logic
        }
    }
}
