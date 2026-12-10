package com.warehouse.shipment.application.port.primary.result;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public record ShipmentReturnRequestResult(ShipmentSnapshot snapshot, DepartmentId destinationDepartmentId) {
}
