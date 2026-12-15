package com.warehouse.deliverymissed.domain.model;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedDetailId;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;

public class DeliveryMissedFactory {

    public DeliveryMissed create(final ShipmentId shipmentId,
                                 final DeliveryAttemptNumber previousAttempts,
                                 final DeliveryMissedInstruction instruction) {
        final DeliveryMissedDetailId deliveryMissedDetailId =
                new DeliveryMissedDetailId(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        return DeliveryMissed.register(deliveryMissedDetailId, shipmentId, previousAttempts, instruction,
                Instant.now());
    }
}
