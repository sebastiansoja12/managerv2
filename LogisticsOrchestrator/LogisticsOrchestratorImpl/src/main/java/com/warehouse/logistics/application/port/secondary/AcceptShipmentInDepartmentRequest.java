package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;

public record AcceptShipmentInDepartmentRequest(TrackingNumber trackingNumber, SupplierId supplierId,
                                                VehicleId vehicleId) {
}
