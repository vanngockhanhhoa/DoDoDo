package org.example.notification.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.notification.kafka.event.FraudDetectedEvent;
import org.example.notification.kafka.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationConsumer {

    @KafkaListener(
            topics = "order.created",
            groupId = "notification-service-group",
            containerFactory = "orderCreatedListenerContainerFactory"
    )
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("[NOTIFY] Order confirmed — userId={} orderNumber={} amount={}",
                event.getUserId(), event.getOrderNumber(), event.getTotalAmount());
        // TODO: extend with email/SMS/push dispatch
    }

    @KafkaListener(
            topics = "fraud.detected",
            groupId = "notification-service-group",
            containerFactory = "fraudDetectedListenerContainerFactory"
    )
    public void onFraudDetected(FraudDetectedEvent event) {
        log.warn("[ALERT] Fraud detected — userId={} orderNumber={} reason=\"{}\" detectedAt={}",
                event.getUserId(), event.getOrderNumber(), event.getReason(), event.getDetectedAt());
        // TODO: extend with security team alert (email/PagerDuty/Slack)
    }
}
