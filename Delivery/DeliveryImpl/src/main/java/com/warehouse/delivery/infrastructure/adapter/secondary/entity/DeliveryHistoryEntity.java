package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.BelongsToTenant;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity(name = "delivery.DeliveryHistoryEntity")
@Table(name = "shipping_delivery_history")
public class DeliveryHistoryEntity extends BelongsToTenant {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Embedded
    @AttributeOverride(name = "id", column = @Column(name = "delivery_id", nullable = false))
    private DeliveryId deliveryId;

    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryHistoryEventType eventType;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    @Column(name = "last_step_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStepStatus lastStepStatus;

    @Column(name = "attempt_result")
    @Enumerated(EnumType.STRING)
    private DeliveryAttemptResult attemptResult;

    @Embedded
    private DeliveryOriginEmbeddable origin;

    @Embedded
    private DeliveryDestinationEmbeddable destination;

    @Embedded
    private DeliveryCarrierEmbeddable carrier;

    @Embedded
    private DeliveryCollectionEmbeddable collectedBy;

    @Embedded
    private DeliveryConditionsEmbeddable conditions;

    @Column(name = "step_count", nullable = false)
    private Integer stepCount;

    protected DeliveryHistoryEntity() {
    }

    private DeliveryHistoryEntity(final DeliveryId deliveryId,
                                  final DeliveryHistoryEventType eventType,
                                  final Instant occurredAt,
                                  final UserId userId,
                                  final DeliveryStatus status,
                                  final DeliveryStepStatus lastStepStatus,
                                  final DeliveryAttemptResult attemptResult,
                                  final DeliveryOriginEmbeddable origin,
                                  final DeliveryDestinationEmbeddable destination,
                                  final DeliveryCarrierEmbeddable carrier,
                                  final DeliveryCollectionEmbeddable collectedBy,
                                  final DeliveryConditionsEmbeddable conditions,
                                  final Integer stepCount) {
        this.id = UUID.randomUUID();
        this.deliveryId = deliveryId;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
        this.userId = userId;
        this.status = status;
        this.lastStepStatus = lastStepStatus;
        this.attemptResult = attemptResult;
        this.origin = origin;
        this.destination = destination;
        this.carrier = carrier;
        this.collectedBy = collectedBy;
        this.conditions = conditions;
        this.stepCount = stepCount;
    }

    public UUID getId() {
        return id;
    }

    public DeliveryId getDeliveryId() {
        return deliveryId;
    }

    public DeliveryHistoryEventType getEventType() {
        return eventType;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public UserId getUserId() {
        return userId;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public DeliveryStepStatus getLastStepStatus() {
        return lastStepStatus;
    }

    public DeliveryAttemptResult getAttemptResult() {
        return attemptResult;
    }

    public DeliveryOriginEmbeddable getOrigin() {
        return origin;
    }

    public DeliveryDestinationEmbeddable getDestination() {
        return destination;
    }

    public DeliveryCarrierEmbeddable getCarrier() {
        return carrier;
    }

    public DeliveryCollectionEmbeddable getCollectedBy() {
        return collectedBy;
    }

    public DeliveryConditionsEmbeddable getConditions() {
        return conditions;
    }

    public Integer getStepCount() {
        return stepCount;
    }

    public static DeliveryHistoryEntityBuilder builder() {
        return new DeliveryHistoryEntityBuilder();
    }

    public static class DeliveryHistoryEntityBuilder {

        private DeliveryId deliveryId;
        private DeliveryHistoryEventType eventType;
        private Instant occurredAt;
        private UserId userId;
        private DeliveryStatus status;
        private DeliveryStepStatus lastStepStatus;
        private DeliveryAttemptResult attemptResult;
        private DeliveryOriginEmbeddable origin;
        private DeliveryDestinationEmbeddable destination;
        private DeliveryCarrierEmbeddable carrier;
        private DeliveryCollectionEmbeddable collectedBy;
        private DeliveryConditionsEmbeddable conditions;
        private Integer stepCount;

        DeliveryHistoryEntityBuilder() {
        }

        public DeliveryHistoryEntityBuilder deliveryId(final DeliveryId deliveryId) {
            this.deliveryId = deliveryId;
            return this;
        }

        public DeliveryHistoryEntityBuilder eventType(final DeliveryHistoryEventType eventType) {
            this.eventType = eventType;
            return this;
        }

        public DeliveryHistoryEntityBuilder occurredAt(final Instant occurredAt) {
            this.occurredAt = occurredAt;
            return this;
        }

        public DeliveryHistoryEntityBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public DeliveryHistoryEntityBuilder status(final DeliveryStatus status) {
            this.status = status;
            return this;
        }

        public DeliveryHistoryEntityBuilder lastStepStatus(final DeliveryStepStatus lastStepStatus) {
            this.lastStepStatus = lastStepStatus;
            return this;
        }

        public DeliveryHistoryEntityBuilder attemptResult(final DeliveryAttemptResult attemptResult) {
            this.attemptResult = attemptResult;
            return this;
        }

        public DeliveryHistoryEntityBuilder origin(final DeliveryOriginEmbeddable origin) {
            this.origin = origin;
            return this;
        }

        public DeliveryHistoryEntityBuilder destination(final DeliveryDestinationEmbeddable destination) {
            this.destination = destination;
            return this;
        }

        public DeliveryHistoryEntityBuilder carrier(final DeliveryCarrierEmbeddable carrier) {
            this.carrier = carrier;
            return this;
        }

        public DeliveryHistoryEntityBuilder collectedBy(final DeliveryCollectionEmbeddable collectedBy) {
            this.collectedBy = collectedBy;
            return this;
        }

        public DeliveryHistoryEntityBuilder conditions(final DeliveryConditionsEmbeddable conditions) {
            this.conditions = conditions;
            return this;
        }

        public DeliveryHistoryEntityBuilder stepCount(final Integer stepCount) {
            this.stepCount = stepCount;
            return this;
        }

        public DeliveryHistoryEntity build() {
            return new DeliveryHistoryEntity(deliveryId, eventType, occurredAt, userId, status, lastStepStatus,
                    attemptResult, origin, destination, carrier, collectedBy, conditions,
                    stepCount);
        }
    }
}
