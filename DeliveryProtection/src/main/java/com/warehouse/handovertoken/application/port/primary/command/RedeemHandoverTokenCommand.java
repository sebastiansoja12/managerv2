package com.warehouse.handovertoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

public record RedeemHandoverTokenCommand(
        ShipmentId shipmentId,
        HandoverTokenCode code,
        TenantId tenantId,
        UserId userId) {

    public boolean hasCode() {
        return code != null && code.value() != null && !code.value().isBlank();
    }
}
