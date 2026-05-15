package org.example.fraud.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionService {

    private static final int ORDER_RATE_LIMIT = 5;
    private static final Duration WINDOW = Duration.ofMinutes(5);

    private final StringRedisTemplate redis;

    /**
     * Returns true if the user has exceeded the order rate limit within the sliding window,
     * indicating potential fraudulent activity.
     */
    public boolean isFraudulent(Long userId) {
        String key = "fraud:rate:" + userId;
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) {
            redis.expire(key, WINDOW);
        }
        log.debug("Fraud check userId={} orderCount={} limit={}", userId, count, ORDER_RATE_LIMIT);
        return count != null && count > ORDER_RATE_LIMIT;
    }

    public long getOrderCount(Long userId) {
        String val = redis.opsForValue().get("fraud:rate:" + userId);
        return val == null ? 0 : Long.parseLong(val);
    }
}
