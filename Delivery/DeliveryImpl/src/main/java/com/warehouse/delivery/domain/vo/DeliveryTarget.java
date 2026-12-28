package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.identificator.PalletId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;

import java.util.Objects;
import java.util.Optional;

public record DeliveryTarget(DeliveryTargetType type, String id) {

    public DeliveryTarget {
        Objects.requireNonNull(type, "Delivery target type is required");
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Delivery target id cannot be blank");
        }
    }

    public Optional<ShipmentId> shipmentId() {
        return type == DeliveryTargetType.SHIPMENT ? Optional.of(new ShipmentId(Long.valueOf(id))) : Optional.empty();
    }

    public static DeliveryTarget shipment(final ShipmentId shipmentId) {
        Objects.requireNonNull(shipmentId, "Shipment id is required");
        return new DeliveryTarget(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }

    public static DeliveryTarget pallet(final PalletId palletId) {
        return new DeliveryTarget(DeliveryTargetType.PALLET, palletId.value());
    }
}
