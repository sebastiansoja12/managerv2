package com.warehouse.returning.infrastructure.adapter.primary.kafka.event;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ShipmentId;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "return.authorized", topic = "return.authorized")
public record ReturnAuthorizedIntegrationEvent(
        UUID eventId,
        ShipmentId shipmentId,
        OperatorId operatorId,
        Instant occurredAt) implements IntegrationEvent {
}
