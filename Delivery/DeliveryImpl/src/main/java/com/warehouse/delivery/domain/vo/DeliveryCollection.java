package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryCollection(SupplierId supplierId,
                                 VehicleId vehicleId,
                                 LocalDateTime collectedAt,
                                 LocalDateTime releasedAt) {

    public static DeliveryCollection startedBy(final SupplierId supplierId, final VehicleId vehicleId) {
        return new DeliveryCollection(supplierId, vehicleId, LocalDateTime.now(), null);
    }

    public DeliveryCollection release() {
        if (this.releasedAt != null) {
            return this;
        }
        return new DeliveryCollection(this.supplierId, this.vehicleId, this.collectedAt, LocalDateTime.now());
    }
}
