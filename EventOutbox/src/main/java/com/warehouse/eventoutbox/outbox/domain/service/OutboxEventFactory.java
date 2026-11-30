package com.warehouse.eventoutbox.outbox.domain.service;

import java.util.Map;
import java.util.function.BooleanSupplier;

import com.warehouse.eventoutbox.integration.model.EventMetadata;
import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxEventStatus;
import com.warehouse.eventoutbox.outbox.domain.model.OutboxEvent;

public class OutboxEventFactory {

    private final BooleanSupplier changeDataCapture;

    public OutboxEventFactory(final BooleanSupplier changeDataCapture) {
        this.changeDataCapture = changeDataCapture;
    }

    public OutboxEvent create(final EventMetadata metadata,
                              final String topic,
                              final String payload,
                              final Map<String, String> headers) {
        return new OutboxEvent(
                metadata.eventId(),
                metadata.eventType(),
                metadata.eventVersion(),
                topic,
                metadata.subject(),
                payload,
                headers,
                metadata.occurredAt(),
                this.changeDataCapture.getAsBoolean() ? OutboxEventStatus.CAPTURED : OutboxEventStatus.PENDING,
                0,
                metadata.occurredAt(),
                null,
                null);
    }
}
