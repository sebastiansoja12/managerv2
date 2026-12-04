package com.warehouse.deliveryreturn.domain.vo;

import java.util.UUID;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;

public record ReturnPackageRequest(UUID id, ShipmentId shipmentId, DepartmentId departmentId,
                                   DeliveryStatus deliveryStatus, Boolean locked) {
}
