package com.warehouse.delivery.domain.vo;

import java.util.Objects;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryCarrier(SupplierId supplierId, VehicleId vehicleId) {

    public DeliveryCarrier {
        Objects.requireNonNull(supplierId, "Supplier id is required");
    }
}
