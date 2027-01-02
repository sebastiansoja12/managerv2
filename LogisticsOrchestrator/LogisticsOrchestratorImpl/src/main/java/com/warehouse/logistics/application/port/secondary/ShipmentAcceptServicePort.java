package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;

public interface ShipmentAcceptServicePort {

    ShipmentId acceptInDepartment(final AcceptShipmentInDepartmentRequest request);
}
