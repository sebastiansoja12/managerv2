package com.warehouse.deliverymissed.domain.model;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedDetailId;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;

import java.time.Clock;
import java.util.UUID;

public class DeliveryMissedFactory {

    private final Clock clock;

    public DeliveryMissedFactory(final Clock clock) {
        this.clock = clock;
    }

    public DeliveryMissed create(final ShipmentId shipmentId,
                                 final TrackingNumber trackingNumber,
                                 final DeliveryAttemptNumber previousAttempts,
                                 final DeliveryMissedInstruction instruction,
                                 final int maxDeliveryAttempts) {
        final DeliveryMissedDetailId deliveryMissedDetailId =
                new DeliveryMissedDetailId(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        return DeliveryMissed.register(deliveryMissedDetailId, shipmentId, trackingNumber, previousAttempts,
                instruction, clock.instant(), maxDeliveryAttempts);
    }
}
