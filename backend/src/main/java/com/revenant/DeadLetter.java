package com.revenant;

import java.time.Instant;

public record DeadLetter(
        String id,
        String topic,
        String key,
        String payload,
        String error,
        int payloadVersion,
        int consumerVersion,
        long processingMillis,
        boolean keyAlreadyProcessed,
        Instant diedAt,
        int attempts) {
}
