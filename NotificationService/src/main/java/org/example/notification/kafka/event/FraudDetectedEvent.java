package org.example.notification.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudDetectedEvent {
    private Long userId;
    private String orderNumber;
    private BigDecimal totalAmount;
    private String reason;
    private LocalDateTime detectedAt;
}
