package com.warehouse.shipment.domain.event;

import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

import java.time.Instant;
import java.util.Optional;

public class ShipmentCreated extends ShipmentChanged implements ShipmentEvent {

    private final ShipmentSnapshot snapshot;

    private final ShipmentDeliveryPlan deliveryPlan;

    private final ShipmentDerivation derivation;

    public ShipmentCreated(final ShipmentSnapshot snapshot, final Instant timestamp) {
        this(snapshot, (ShipmentDerivation) null, timestamp);
    }

    public ShipmentCreated(final ShipmentSnapshot snapshot, final ShipmentDeliveryPlan deliveryPlan,
                           final Instant timestamp) {
        super(snapshot, timestamp);
        this.snapshot = snapshot;
        this.deliveryPlan = deliveryPlan;
        this.derivation = null;
    }

    public ShipmentCreated(final ShipmentSnapshot snapshot, final ShipmentDerivation derivation,
                           final Instant timestamp) {
        super(snapshot, timestamp);
        this.snapshot = snapshot;
        this.deliveryPlan = null;
        this.derivation = derivation;
    }

    @Override
    public ShipmentSnapshot getSnapshot() {
        return snapshot;
    }

    public Optional<ShipmentDeliveryPlan> getDeliveryPlan() {
        return Optional.ofNullable(deliveryPlan);
    }

    public Optional<ShipmentDerivation> getDerivation() {
        return Optional.ofNullable(derivation);
    }
}
