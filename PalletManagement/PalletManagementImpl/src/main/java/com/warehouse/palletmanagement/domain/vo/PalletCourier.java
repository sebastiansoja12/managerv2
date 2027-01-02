package com.warehouse.palletmanagement.domain.vo;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record PalletCourier(SupplierId supplierId, VehicleId vehicleId) {
}
