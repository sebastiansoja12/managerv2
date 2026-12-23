package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;

public class DeliveryReadModelMapper {

    public DeliveryReadEntity toEntity(final DeliveryReadModelSnapshot delivery) {
        return DeliveryReadEntity.builder()
                .id(delivery.deliveryId())
                .shipmentId(delivery.shipmentId())
                .targetType(delivery.targetType())
                .targetId(delivery.targetId())
                .type(delivery.type())
                .deliveryStatus(delivery.deliveryStatus())
                .status(delivery.status())
                .originDepartmentId(delivery.originDepartmentId())
                .destinationDepartmentId(delivery.destinationDepartmentId())
                .currentDepartmentId(delivery.currentDepartmentId())
                .method(delivery.method())
                .stepCount(delivery.stepCount())
                .created(delivery.createdAt())
                .deliveredAt(delivery.deliveredAt())
                .supplierId(delivery.supplierId())
                .lastStepStatus(delivery.lastStepStatus())
                .lastStepOutcome(delivery.lastStepOutcome())
                .lastEventAt(delivery.occurredAt())
                .build();
    }

    public DeliveryReadItem toItem(final DeliveryReadEntity entity) {
        return new DeliveryReadItem(entity.getId(), entity.getShipmentId(), entity.getTargetType(),
                entity.getTargetId(), entity.getType(), entity.getDeliveryStatus(), entity.getStatus(),
                entity.getOriginDepartmentId(), entity.getDestinationDepartmentId(), entity.getCurrentDepartmentId(),
                entity.getMethod(),
                entity.getStepCount(), entity.getCreated(), entity.getDeliveredAt(), entity.getSupplierId(),
                entity.getLastStepStatus());
    }
}
