package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;

public record ReturnTokenCodeCommand(ShipmentId shipmentId, String token, OperatorId operatorId, UserId userId) {
}
