package com.warehouse.returntoken.application.event;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@IntegrationEventType(value = "return-token.redeemed", topic = ReturnTokenTopics.REDEEMED)
public record ReturnTokenRedeemedIntegrationEvent(
        UUID eventId,
        ReturnTokenId returnTokenId,
        ShipmentId shipmentId,
        DepartmentId departmentId,
        OperatorId operatorId,
        Instant occurredAt) implements ReturnTokenIntegrationEvent {
}
