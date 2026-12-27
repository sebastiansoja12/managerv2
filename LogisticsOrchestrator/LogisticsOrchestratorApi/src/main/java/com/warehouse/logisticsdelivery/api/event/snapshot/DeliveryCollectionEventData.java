package com.warehouse.logisticsdelivery.api.event.snapshot;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

import java.time.LocalDateTime;

public record DeliveryCollectionEventData(
        SupplierId supplierId,
        VehicleId vehicleId,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime collectedAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime releasedAt
) {
}
