package com.warehouse.shipment.domain.vo;

import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;

public record ShipmentDerivation(ShipmentId sourceShipmentId,
                                 ShipmentDerivationType type,
                                 DepartmentId destinationDepartmentId) {
}
