package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

import java.time.LocalDateTime;

@Embeddable
public record DeliveryCollectionEmbeddable(
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "collected_by_supplier_id"))
        SupplierId supplierId,
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "collected_by_vehicle_id"))
        VehicleId vehicleId,
        @Column(name = "collected_at")
        LocalDateTime collectedAt,
        @Column(name = "collection_released_at")
        LocalDateTime releasedAt) {
}
