package org.example.fraud.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.fraud.kafka.event.FraudDetectedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudEventProducer {

    public static final String TOPIC = "fraud.detected";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishFraudDetected(FraudDetectedEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getUserId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish [{}] userId={}: {}", TOPIC, event.getUserId(), ex.getMessage());
                    } else {
                        log.warn("Published [{}] userId={} order={} reason={}",
                                TOPIC, event.getUserId(), event.getOrderNumber(), event.getReason());
                    }
                });
    }
}
