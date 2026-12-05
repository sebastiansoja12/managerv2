package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;

public record ReturnPackageRequest(ShipmentId shipmentId, DepartmentId departmentId, DeliveryStatus deliveryStatus,
                                   Boolean locked) {
}
