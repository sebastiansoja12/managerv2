package com.warehouse.shipment.domain.event;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;
import java.util.Optional;

public class ShipmentDestinationChanged extends ShipmentStatusChanged implements ShipmentEvent {

    private final DepartmentId destinationDepartmentId;

    public ShipmentDestinationChanged(final ShipmentSnapshot snapshot, final Instant timestamp) {
        this(snapshot, null, timestamp);
    }

    public ShipmentDestinationChanged(final ShipmentSnapshot snapshot, final DepartmentId destinationDepartmentId,
                                      final Instant timestamp) {
        super(snapshot, timestamp);
        this.destinationDepartmentId = destinationDepartmentId;
    }

    public Optional<DepartmentId> getDestinationDepartmentId() {
        return Optional.ofNullable(destinationDepartmentId);
    }
}
