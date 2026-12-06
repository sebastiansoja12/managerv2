package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.returntoken.domain.enumeration.DeliveryStatus;
import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;

public record ReturnPackageRequest(ShipmentId shipmentId, DepartmentId departmentId, DeliveryStatus deliveryStatus,
                                   Boolean locked) {
}
