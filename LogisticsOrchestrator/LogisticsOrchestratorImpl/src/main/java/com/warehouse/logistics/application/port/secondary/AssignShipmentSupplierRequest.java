package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record AssignShipmentSupplierRequest(ShipmentId shipmentId, SupplierId supplierId, VehicleId vehicleId) {
}
