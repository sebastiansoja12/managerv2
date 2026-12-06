package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record ReturnTokenCodeCommand(ShipmentId shipmentId, String token, OperatorId operatorId, UserId userId) {
}
