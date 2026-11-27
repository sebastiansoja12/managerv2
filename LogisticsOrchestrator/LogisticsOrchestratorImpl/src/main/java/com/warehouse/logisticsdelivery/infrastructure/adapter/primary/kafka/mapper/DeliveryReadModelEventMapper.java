package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka.mapper;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.logisticsdelivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;

public class DeliveryReadModelEventMapper {

    public DeliveryReadModelSnapshot map(final DeliveryChangedIntegrationEvent event) {
        final DeliveryEventData payload = event.payload();
        return new DeliveryReadModelSnapshot(
                payload.deliveryId(),
                payload.shipmentId(),
                DeliveryTargetType.valueOf(payload.targetType()),
                payload.targetId(),
                DeliveryType.valueOf(payload.type()),
                payload.deliveryStatus() == null ? null : DeliveryStatus.valueOf(payload.deliveryStatus()),
                DeliveryLifecycleStatus.valueOf(payload.lifecycleStatus()),
                payload.originDepartmentId(),
                payload.destinationDepartmentId(),
                payload.currentDepartmentId(),
                payload.deliveryMethod() == null ? null : DeliveryMethod.valueOf(payload.deliveryMethod()),
                payload.stepCount(),
                payload.createdAt(),
                payload.deliveredAt(),
                event.occurredAt());
    }
}
