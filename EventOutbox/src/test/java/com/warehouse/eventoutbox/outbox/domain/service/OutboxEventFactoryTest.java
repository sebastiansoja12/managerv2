package com.warehouse.eventoutbox.outbox.domain.service;

import static com.warehouse.eventoutbox.outbox.OutboxFixture.NOW;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.warehouse.eventoutbox.integration.model.EventId;
import com.warehouse.eventoutbox.integration.model.EventMetadata;
import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxEventStatus;
import com.warehouse.eventoutbox.outbox.domain.model.OutboxEvent;

class OutboxEventFactoryTest {

    private static final EventMetadata METADATA = new EventMetadata(
            EventId.nextId(), "shipment.created", 1, NOW, "manager-application", "SH-1", Map.of());

    @Test
    void shouldCreatePendingEventForRelay() {
        final OutboxEvent outboxEvent = new OutboxEventFactory(() -> false)
                .create(METADATA, "shipment.created", "{}", Map.of());

        assertThat(outboxEvent.getStatus()).isEqualTo(OutboxEventStatus.PENDING);
        assertThat(outboxEvent.getNextAttemptAt()).isEqualTo(NOW);
    }

    @Test
    void shouldCreateCapturedEventForChangeDataCapture() {
        final OutboxEvent outboxEvent = new OutboxEventFactory(() -> true)
                .create(METADATA, "shipment.created", "{}", Map.of());

        assertThat(outboxEvent.getStatus()).isEqualTo(OutboxEventStatus.CAPTURED);
        assertThat(outboxEvent.getMessageKey()).isEqualTo("SH-1");
    }
}
