package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryHistoryEntity;

public class DeliveryHistoryEntityMapper {

    private final DeliveryEmbeddableMapper embeddableMapper = new DeliveryEmbeddableMapper();

    public DeliveryHistoryEntity toEntity(final DeliveryHistoryEntry entry) {
        return DeliveryHistoryEntity.builder()
                .deliveryId(entry.deliveryId())
                .eventType(entry.eventType())
                .occurredAt(entry.occurredAt())
                .userId(entry.userId())
                .status(entry.status())
                .lastStepStatus(entry.lastStepStatus())
                .attemptResult(entry.attemptResult())
                .origin(embeddableMapper.toEmbeddable(entry.origin()))
                .destination(embeddableMapper.toEmbeddable(entry.destination()))
                .carrier(embeddableMapper.toEmbeddable(entry.carrier()))
                .collectedBy(embeddableMapper.toEmbeddable(entry.collectedBy()))
                .conditions(embeddableMapper.toEmbeddable(entry.conditions()))
                .stepCount(entry.stepCount())
                .build();
    }

    public DeliveryHistoryEntry toEntry(final DeliveryHistoryEntity entity) {
        return new DeliveryHistoryEntry(entity.getDeliveryId(), entity.getEventType(), entity.getOccurredAt(),
                entity.getUserId(), entity.getStatus(), entity.getLastStepStatus(), entity.getAttemptResult(),
                embeddableMapper.toDomain(entity.getOrigin()), embeddableMapper.toDomain(entity.getDestination()),
                embeddableMapper.toDomain(entity.getCarrier()), embeddableMapper.toDomain(entity.getCollectedBy()),
                embeddableMapper.toDomain(entity.getConditions()), entity.getStepCount());
    }
}
