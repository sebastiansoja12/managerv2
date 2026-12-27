package com.warehouse.logisticsdelivery.application.port.primary.command;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;

public record ApplyShipmentStatusCommand(ShipmentId shipmentId,
                                         ShipmentStatus shipmentStatus,
                                         ShipmentId shipmentRelatedId,
                                         Boolean signatureRequired,
                                         UserId userId,
                                         DepartmentId departmentId,
                                         SupplierId supplierId) {
}
