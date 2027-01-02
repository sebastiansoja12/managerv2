package com.warehouse.shipment.domain.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentAcceptedInDepartment extends ShipmentStatusChanged implements ShipmentEvent {

    private final SupplierId supplierId;

    private final VehicleId vehicleId;

    public ShipmentAcceptedInDepartment(final ShipmentSnapshot previousSnapshot,
                                        final ShipmentSnapshot snapshot,
                                        final SupplierId supplierId,
                                        final VehicleId vehicleId,
                                        final Instant timestamp) {
        super(previousSnapshot, snapshot, timestamp);
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public VehicleId getVehicleId() {
        return vehicleId;
    }
}
