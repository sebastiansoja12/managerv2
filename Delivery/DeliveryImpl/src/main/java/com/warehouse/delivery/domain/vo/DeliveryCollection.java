package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;
import java.util.Objects;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryCollection(SupplierId supplierId,
                                 VehicleId vehicleId,
                                 LocalDateTime collectedAt,
                                 LocalDateTime releasedAt) {

    public static DeliveryCollection startedBy(final DeliveryCarrier carrier, final LocalDateTime collectedAt) {
        return new DeliveryCollection(carrier.supplierId(), carrier.vehicleId(), collectedAt, null);
    }

    public DeliveryCollection release(final LocalDateTime releaseTime) {
        return this.releasedAt != null ? this
                : new DeliveryCollection(this.supplierId, this.vehicleId, this.collectedAt, releaseTime);
    }

    public boolean isHeldBy(final DeliveryCarrier carrier) {
        return this.releasedAt == null && this.supplierId.equals(carrier.supplierId())
                && Objects.equals(this.vehicleId, carrier.vehicleId());
    }
}
