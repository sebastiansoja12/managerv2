package com.warehouse.returntoken.application.port.primary.command;

import java.util.List;

import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record RevokeReturnTokensCommand(List<ShipmentId> shipmentIds, TenantId tenantId, UserId revokedBy) {
}
