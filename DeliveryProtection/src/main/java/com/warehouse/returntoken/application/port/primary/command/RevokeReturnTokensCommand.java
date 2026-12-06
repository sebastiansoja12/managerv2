package com.warehouse.returntoken.application.port.primary.command;

import java.util.List;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record RevokeReturnTokensCommand(List<ShipmentId> shipmentIds, OperatorId operatorId, UserId revokedBy) {
}
