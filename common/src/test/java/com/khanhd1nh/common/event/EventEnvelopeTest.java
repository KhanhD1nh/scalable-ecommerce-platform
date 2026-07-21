package com.khanhd1nh.common.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventEnvelopeTest {

    @Test
    void createPopulatesRequiredMetadata() {
        EventEnvelope<String> envelope = EventEnvelope.create(
                "OrderCreatedEvent",
                "order-123",
                "order-service",
                "trace-123",
                "payload"
        );

        assertThat(envelope.eventId()).isNotNull();
        assertThat(envelope.eventType()).isEqualTo("OrderCreatedEvent");
        assertThat(envelope.aggregateId()).isEqualTo("order-123");
        assertThat(envelope.producer()).isEqualTo("order-service");
        assertThat(envelope.timestamp()).isNotNull();
        assertThat(envelope.traceId()).isEqualTo("trace-123");
        assertThat(envelope.payload()).isEqualTo("payload");
    }
}
