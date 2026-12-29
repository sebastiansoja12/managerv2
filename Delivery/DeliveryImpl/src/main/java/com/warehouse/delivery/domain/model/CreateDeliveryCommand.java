package com.warehouse.delivery.domain.model;

import java.time.Instant;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public record CreateDeliveryCommand(DeliveryTarget target,
                                    DeliveryOrigin origin,
                                    DeliveryDestination destination,
                                    DeliveryCarrier carrier,
                                    DeliveryConditions conditions,
                                    UserId userId,
                                    Instant requestedAt) {

    public boolean manual() {
        return this.requestedAt == null;
    }
}
