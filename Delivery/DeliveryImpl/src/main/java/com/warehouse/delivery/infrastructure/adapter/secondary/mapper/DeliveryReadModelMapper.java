package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryTargetEmbeddable;

public class DeliveryReadModelMapper {

    public DeliveryReadEntity toEntity(final DeliveryReadModelSnapshot readModel) {
        final DeliverySnapshot delivery = readModel.delivery();
        return DeliveryReadEntity.builder()
                .id(delivery.deliveryId())
                .shipmentId(delivery.target().shipmentId().orElse(null))
                .target(new DeliveryTargetEmbeddable(delivery.target().type(), delivery.target().id()))
                .status(delivery.status())
                .originDepartmentId(delivery.origin().departmentId())
                .destinationDepartmentId(delivery.destination().departmentId())
                .currentDepartmentId(delivery.currentDepartmentId())
                .destinationMethod(delivery.destination().method())
                .stepCount(delivery.steps().size())
                .createdAt(delivery.createdAt())
                .closedAt(delivery.closedAt())
                .supplierId(delivery.carrier() == null ? null : delivery.carrier().supplierId())
                .lastStepStatus(readModel.lastStep().status())
                .attemptResult(readModel.lastStep().attemptResult())
                .lastEventAt(readModel.occurredAt())
                .build();
    }

    public DeliveryReadItem toItem(final DeliveryReadEntity entity) {
        return new DeliveryReadItem(entity.getId(), entity.getShipmentId(), entity.getTarget().type(),
                entity.getTarget().id(), entity.getStatus(), entity.getOriginDepartmentId(),
                entity.getDestinationDepartmentId(), entity.getCurrentDepartmentId(), entity.getDestinationMethod(),
                entity.getStepCount(), entity.getCreatedAt(), entity.getClosedAt(), entity.getSupplierId(),
                entity.getLastStepStatus(), entity.getAttemptResult());
    }
}
