package com.warehouse.delivery.api.dto;

import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record CourierTransferDto(List<DeliveryId> deliveryIds,
                                 SupplierId currentSupplierId,
                                 SupplierId nextSupplierId,
                                 VehicleId nextVehicleId) {
}
