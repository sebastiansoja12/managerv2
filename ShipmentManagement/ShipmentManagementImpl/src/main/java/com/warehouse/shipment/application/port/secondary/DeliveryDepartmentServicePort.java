package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;

import java.util.Optional;

public interface DeliveryDepartmentServicePort {

    Optional<DepartmentId> findOriginDepartmentId(final ShipmentId shipmentId);

    Optional<DepartmentId> findDestinationDepartmentId(final ShipmentId shipmentId);
}
