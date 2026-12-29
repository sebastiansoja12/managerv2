package com.warehouse.delivery.api.event.snapshot;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryCollectionEventData(
        SupplierId supplierId,
        VehicleId vehicleId,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime collectedAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime releasedAt
) {
}
