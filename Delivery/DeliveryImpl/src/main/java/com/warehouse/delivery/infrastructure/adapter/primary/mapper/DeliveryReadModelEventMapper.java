package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public class DeliveryReadModelEventMapper {

    public DeliveryReadModelSnapshot map(final DeliveryChangedIntegrationEvent event) {
        final DeliveryEventData delivery = event.payload();
        return new DeliveryReadModelSnapshot(
                delivery.deliveryId(),
                new DeliveryTarget(DeliveryTargetType.valueOf(delivery.targetType()), delivery.targetId()),
                delivery.status(),
                delivery.originDepartmentId(),
                delivery.destinationDepartmentId(),
                delivery.currentDepartmentId(),
                DeliveryMethod.valueOf(delivery.deliveryMethod()),
                delivery.stepCount(),
                delivery.createdAt(),
                delivery.closedAt(),
                delivery.supplierId(),
                delivery.lastStep().status(),
                delivery.lastStep().attemptResult(),
                event.occurredAt());
    }
}
