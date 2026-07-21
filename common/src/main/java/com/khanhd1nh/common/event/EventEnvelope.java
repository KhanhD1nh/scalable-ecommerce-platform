package com.khanhd1nh.common.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        @NotNull UUID eventId,
        @NotBlank String eventType,
        @NotBlank String aggregateId,
        @NotBlank String producer,
        @NotNull Instant timestamp,
        String traceId,
        @NotNull T payload
) {
    public static <T> EventEnvelope<T> create(
            String eventType,
            String aggregateId,
            String producer,
            String traceId,
            T payload
    ) {
        return new EventEnvelope<>(
                UUID.randomUUID(),
                eventType,
                aggregateId,
                producer,
                Instant.now(),
                traceId,
                payload
        );
    }
}
