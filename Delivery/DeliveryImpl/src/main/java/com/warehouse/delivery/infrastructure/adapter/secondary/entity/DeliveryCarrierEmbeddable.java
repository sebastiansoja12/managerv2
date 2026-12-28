package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public record DeliveryCarrierEmbeddable(
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
        SupplierId supplierId,
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "vehicle_id"))
        VehicleId vehicleId) {
}
