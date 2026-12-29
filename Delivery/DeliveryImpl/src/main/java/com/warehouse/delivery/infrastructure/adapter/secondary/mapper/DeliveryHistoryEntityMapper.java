package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import java.time.Instant;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryHistoryEntity;

public class DeliveryHistoryEntityMapper {

    private final DeliveryEmbeddableMapper embeddableMapper = new DeliveryEmbeddableMapper();

    public DeliveryHistoryEntity toEntity(final DeliveryHistoryEventType eventType, final DeliverySnapshot delivery,
                                          final UserId userId, final Instant occurredAt) {
        final DeliveryStepSnapshot lastStep = delivery.steps().getLast();
        return DeliveryHistoryEntity.builder()
                .deliveryId(delivery.deliveryId())
                .eventType(eventType)
                .occurredAt(occurredAt)
                .userId(userId)
                .status(delivery.status())
                .lastStepStatus(lastStep.status())
                .attemptResult(lastStep.attemptResult())
                .origin(embeddableMapper.toEmbeddable(delivery.origin()))
                .destination(embeddableMapper.toEmbeddable(delivery.destination()))
                .carrier(embeddableMapper.toEmbeddable(delivery.carrier()))
                .collectedBy(embeddableMapper.toEmbeddable(delivery.collectedBy()))
                .conditions(embeddableMapper.toEmbeddable(delivery.conditions()))
                .stepCount(delivery.steps().size())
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
