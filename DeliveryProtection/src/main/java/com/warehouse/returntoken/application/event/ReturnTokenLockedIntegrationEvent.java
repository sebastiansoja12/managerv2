package com.warehouse.returntoken.application.event;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ReturnTokenId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@IntegrationEventType(value = "return-token.locked", topic = ReturnTokenTopics.LOCKED)
public record ReturnTokenLockedIntegrationEvent(
        UUID eventId,
        ReturnTokenId returnTokenId,
        ShipmentId shipmentId,
        DepartmentId departmentId,
        OperatorId operatorId,
        Instant occurredAt) implements ReturnTokenIntegrationEvent {
}
