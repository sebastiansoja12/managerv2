package com.warehouse.returntoken.application.event;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@IntegrationEventType(value = "return-token.revoked", topic = ReturnTokenTopics.REVOKED)
public record ReturnTokenRevokedIntegrationEvent(
        UUID eventId,
        ReturnTokenId returnTokenId,
        ShipmentId shipmentId,
        DepartmentId departmentId,
        TenantId tenantId,
        String revocationReason,
        Instant occurredAt) implements ReturnTokenIntegrationEvent {
}
