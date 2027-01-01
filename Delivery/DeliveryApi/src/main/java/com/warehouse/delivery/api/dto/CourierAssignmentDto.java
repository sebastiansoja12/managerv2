package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record CourierAssignmentDto(DeliveryId deliveryId, Long version, SupplierId supplierId, VehicleId vehicleId) {
}
