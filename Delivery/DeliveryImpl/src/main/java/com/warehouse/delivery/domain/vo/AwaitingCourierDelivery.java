package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.model.Delivery;

public record AwaitingCourierDelivery(DeliveryId deliveryId,
                                      DeliveryTarget target,
                                      Long version,
                                      boolean inDestinationDepartment,
                                      boolean awaitingCourier,
                                      DeliveryAssignmentCursor position) {

    public static AwaitingCourierDelivery of(final Delivery delivery, final DeliveryAssignmentCursor position) {
        return new AwaitingCourierDelivery(delivery.deliveryId(), delivery.target(), delivery.state().version(),
                delivery.isInDestinationDepartment(), delivery.isAwaitingCourierAtDestination(), position);
    }
}
