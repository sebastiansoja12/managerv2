package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public record ReturnTokenCodeCommand(ShipmentId shipmentId, ReturnTokenCode code, OperatorId operatorId, UserId userId) {
}
