package org.example.order.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.order.kafka.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderEventConsumer {

    @KafkaListener(
            topics = "order.created",
            groupId = "order-service-group",
            containerFactory = "orderCreatedListenerContainerFactory"
    )
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Received [order.created] orderId={} orderNumber={} userId={} amount={} status={}",
                event.getOrderId(),
                event.getOrderNumber(),
                event.getUserId(),
                event.getTotalAmount(),
                event.getStatus());
    }
}
