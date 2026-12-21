package com.warehouse.handovertoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

public record RedeemHandoverTokenCommand(
        ShipmentId shipmentId,
        HandoverTokenCode code,
        OperatorId operatorId,
        UserId userId) {

    public boolean hasCode() {
        return code != null && code.value() != null && !code.value().isBlank();
    }
}
