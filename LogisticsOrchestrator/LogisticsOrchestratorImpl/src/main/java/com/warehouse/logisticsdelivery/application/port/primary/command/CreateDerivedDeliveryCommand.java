package com.warehouse.logisticsdelivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;

public record CreateDerivedDeliveryCommand(ShipmentId shipmentId,
                                           Boolean signatureRequired,
                                           UserId userId,
                                           DepartmentId destinationDepartmentId) {

    public CreateDerivedDeliveryCommand(final ShipmentId shipmentId, final Boolean signatureRequired,
                                        final UserId userId) {
        this(shipmentId, signatureRequired, userId, null);
    }
}
