package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.domain.vo.DeliveryRequestTimes;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryState;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryStepEntity;

public class DeliveryEntityMapper {

    private final DeliveryEmbeddableMapper embeddableMapper = new DeliveryEmbeddableMapper();

    public Delivery toDomain(final DeliveryEntity entity) {
        return Delivery.rehydrate(new DeliveryState(new DeliverySnapshot(
                entity.getId(),
                embeddableMapper.toDomain(entity.getTarget()),
                entity.getStatus(),
                entity.getCancelReason(),
                embeddableMapper.toDomain(entity.getOrigin()),
                embeddableMapper.toDomain(entity.getDestination()),
                embeddableMapper.toDomain(entity.getCarrier()),
                embeddableMapper.toDomain(entity.getCollectedBy()),
                null,
                null,
                embeddableMapper.toDomain(entity.getConditions()),
                entity.getCreatedAt(),
                entity.getClosedAt(),
                entity.getDeliverySteps().stream().map(this::toDomain).toList()),
                new DeliveryRequestTimes(entity.getLifecycleRequestedAt(), entity.getRouteRequestedAt()),
                entity.getVersion()));
    }

    public DeliveryEntity toEntity(final Delivery delivery) {
        final DeliveryState state = delivery.state();
        final DeliverySnapshot snapshot = state.snapshot();
        return new DeliveryEntity(
                snapshot.deliveryId(),
                embeddableMapper.toEmbeddable(snapshot.target()),
                snapshot.status(),
                snapshot.cancelReason(),
                embeddableMapper.toEmbeddable(snapshot.origin()),
                embeddableMapper.toEmbeddable(snapshot.destination()),
                snapshot.acceptedAt() == null ? snapshot.createdAt() : snapshot.acceptedAt(),
                embeddableMapper.toEmbeddable(snapshot.carrier()),
                embeddableMapper.toEmbeddable(snapshot.collectedBy()),
                embeddableMapper.toEmbeddable(snapshot.conditions()),
                snapshot.createdAt(),
                snapshot.closedAt(),
                state.requestTimes().lifecycleRequestedAt(),
                state.requestTimes().routeRequestedAt(),
                snapshot.steps().stream().map(this::toEntity).toList(),
                state.version());
    }

    private DeliveryStepSnapshot toDomain(final DeliveryStepEntity entity) {
        return new DeliveryStepSnapshot(
                entity.getId(),
                entity.getStepNumber(),
                entity.getStatus(),
                embeddableMapper.toDomain(entity.getLocation()),
                entity.getAttemptResult(),
                entity.getOccurredAt(),
                entity.getUserId(),
                embeddableMapper.toDomain(entity.getCarrier()),
                entity.getComment(),
                entity.getSignatureId(),
                embeddableMapper.toDomain(entity.getHandoverReceipt()));
    }

    private DeliveryStepEntity toEntity(final DeliveryStepSnapshot step) {
        return new DeliveryStepEntity(
                step.id(),
                step.stepNumber(),
                step.status(),
                step.attemptResult(),
                embeddableMapper.toEmbeddable(step.location()),
                step.occurredAt(),
                step.userId(),
                embeddableMapper.toEmbeddable(step.carrier()),
                step.comment(),
                step.signatureId(),
                embeddableMapper.toEmbeddable(step.handoverReceipt()));
    }
}
