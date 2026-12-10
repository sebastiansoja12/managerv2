package com.warehouse.returning.api.event;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;
import com.warehouse.returning.api.identificator.OperatorId;
import com.warehouse.returning.api.identificator.ProcessId;
import com.warehouse.returning.api.identificator.ShipmentId;

@IntegrationEventType(value = "return.token-redemption.recorded", topic = ReturnTopics.TOKEN_REDEMPTION_RECORDED)
public record ReturnTokenRedemptionRecordedIntegrationEvent(
        UUID eventId,
        ProcessId processId,
        ShipmentId shipmentId,
        OperatorId operatorId,
        String request,
        String response,
        String faultDescription,
        Instant occurredAt) implements IntegrationEvent, IntegrationEventKey {

    @Override
    public String eventKey() {
        return String.valueOf(processId.value());
    }
}
