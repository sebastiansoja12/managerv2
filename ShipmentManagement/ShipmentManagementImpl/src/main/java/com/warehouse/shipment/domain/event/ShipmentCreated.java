package com.warehouse.shipment.domain.event;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;
import java.util.Optional;

public class ShipmentCreated extends ShipmentChanged implements ShipmentEvent {

    private final ShipmentSnapshot snapshot;

    private final ShipmentDeliveryPlan deliveryPlan;

    private final DepartmentId derivedDestinationDepartmentId;

    public ShipmentCreated(final ShipmentSnapshot snapshot, final Instant timestamp) {
        this(snapshot, (DepartmentId) null, timestamp);
    }

    public ShipmentCreated(final ShipmentSnapshot snapshot, final ShipmentDeliveryPlan deliveryPlan,
                           final Instant timestamp) {
        super(snapshot, timestamp);
        this.snapshot = snapshot;
        this.deliveryPlan = deliveryPlan;
        this.derivedDestinationDepartmentId = null;
    }

    public ShipmentCreated(final ShipmentSnapshot snapshot, final DepartmentId derivedDestinationDepartmentId,
                           final Instant timestamp) {
        super(snapshot, timestamp);
        this.snapshot = snapshot;
        this.deliveryPlan = null;
        this.derivedDestinationDepartmentId = derivedDestinationDepartmentId;
    }

    @Override
    public ShipmentSnapshot getSnapshot() {
        return snapshot;
    }

    public Optional<ShipmentDeliveryPlan> getDeliveryPlan() {
        return Optional.ofNullable(deliveryPlan);
    }

    public Optional<DepartmentId> getDerivedDestinationDepartmentId() {
        return Optional.ofNullable(derivedDestinationDepartmentId);
    }
}
