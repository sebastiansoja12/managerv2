package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.identificator.DeliveryId;

public record AwaitingCourierDeliveryDto(DeliveryId deliveryId,
                                         DeliveryTargetDto target,
                                         Long version,
                                         boolean inDestinationDepartment,
                                         boolean awaitingCourier,
                                         AssignmentPositionDto position) {
}
