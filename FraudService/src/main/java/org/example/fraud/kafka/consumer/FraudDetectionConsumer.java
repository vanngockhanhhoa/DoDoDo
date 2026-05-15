package org.example.fraud.kafka.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.fraud.kafka.event.FraudDetectedEvent;
import org.example.fraud.kafka.event.OrderCreatedEvent;
import org.example.fraud.kafka.producer.FraudEventProducer;
import org.example.fraud.service.FraudDetectionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionConsumer {

    private final FraudDetectionService fraudDetectionService;
    private final FraudEventProducer fraudEventProducer;

    @KafkaListener(
            topics = "order.created",
            groupId = "fraud-service-group",
            containerFactory = "orderCreatedListenerContainerFactory"
    )
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Fraud check: orderId={} userId={} amount={}", event.getOrderId(), event.getUserId(), event.getTotalAmount());

        if (fraudDetectionService.isFraudulent(event.getUserId())) {
            long count = fraudDetectionService.getOrderCount(event.getUserId());
            log.warn("FRAUD DETECTED: userId={} placed {} orders in 5 minutes", event.getUserId(), count);

            fraudEventProducer.publishFraudDetected(FraudDetectedEvent.builder()
                    .userId(event.getUserId())
                    .orderNumber(event.getOrderNumber())
                    .totalAmount(event.getTotalAmount())
                    .reason("Exceeded " + count + " orders within 5-minute window")
                    .detectedAt(LocalDateTime.now())
                    .build());
        }
    }
}
