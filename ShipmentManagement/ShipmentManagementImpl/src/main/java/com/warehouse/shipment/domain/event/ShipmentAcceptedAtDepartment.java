package com.warehouse.shipment.domain.event;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;

public class ShipmentAcceptedAtDepartment extends ShipmentStatusChanged implements ShipmentEvent {
    private final SupplierCode supplierCode;

	public ShipmentAcceptedAtDepartment(final ShipmentSnapshot previousSnapshot, final ShipmentSnapshot snapshot,
			final Instant timestamp, final SupplierCode supplierCode) {
        super(previousSnapshot, snapshot, timestamp);
        this.supplierCode = supplierCode;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }
}
