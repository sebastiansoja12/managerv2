package com.warehouse.logisticsassignment.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

import java.util.List;

public record ReassignCourierWorkCommand(List<DeliveryId> deliveryIds,
                                         SupplierId currentSupplierId,
                                         SupplierId nextSupplierId,
                                         VehicleId nextVehicleId) {
}
