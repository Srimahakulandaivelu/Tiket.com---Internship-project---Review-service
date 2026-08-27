package com.example.reviewService.kafka.model;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        String version,
        Instant timestamp,
        String source,
        String correlationId,
        T data
) {
}
