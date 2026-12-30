package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryTargetEmbeddable;

public class DeliveryReadModelMapper {

    public DeliveryReadEntity toEntity(final DeliveryReadModelSnapshot delivery) {
        return DeliveryReadEntity.builder()
                .id(delivery.deliveryId())
                .target(new DeliveryTargetEmbeddable(delivery.target().type(), delivery.target().id()))
                .status(delivery.status())
                .originDepartmentId(delivery.originDepartmentId())
                .destinationDepartmentId(delivery.destinationDepartmentId())
                .currentDepartmentId(delivery.currentDepartmentId())
                .destinationMethod(delivery.deliveryMethod())
                .stepCount(delivery.stepCount())
                .createdAt(delivery.createdAt())
                .closedAt(delivery.closedAt())
                .supplierId(delivery.supplierId())
                .lastStepStatus(delivery.lastStepStatus())
                .attemptResult(delivery.attemptResult())
                .lastEventAt(delivery.occurredAt())
                .build();
    }

    public DeliveryReadItem toItem(final DeliveryReadEntity entity) {
        return new DeliveryReadItem(entity.getId(),
                new DeliveryTarget(entity.getTarget().type(), entity.getTarget().id()), entity.getStatus(), entity.getOriginDepartmentId(),
                entity.getDestinationDepartmentId(), entity.getCurrentDepartmentId(), entity.getDestinationMethod(),
                entity.getStepCount(), entity.getCreatedAt(), entity.getClosedAt(), entity.getSupplierId(),
                entity.getLastStepStatus(), entity.getAttemptResult());
    }
}
