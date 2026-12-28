package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.model.BelongsToTenant;
import com.warehouse.delivery.domain.enumeration.*;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity(name = "delivery.DeliveryReadEntity")
@Table(name = "shipping_delivery_rd")
public class DeliveryReadEntity extends BelongsToTenant {

    @EmbeddedId
    @AttributeOverride(name = "id", column = @Column(name = "id", nullable = false))
    private DeliveryId id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    @Embedded
    private DeliveryTargetEmbeddable target;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "origin_department_id"))
    private DepartmentId originDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "destination_department_id"))
    private DepartmentId destinationDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "current_department_id"))
    private DepartmentId currentDepartmentId;

    @Column(name = "destination_method")
    @Enumerated(EnumType.STRING)
    private DeliveryMethod destinationMethod;

    @Column(name = "step_count", nullable = false)
    private Integer stepCount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
    private SupplierId supplierId;

    @Column(name = "last_step_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStepStatus lastStepStatus;

    @Column(name = "attempt_result")
    @Enumerated(EnumType.STRING)
    private DeliveryAttemptResult attemptResult;

    @Column(name = "last_event_at", nullable = false)
    private Instant lastEventAt;

    protected DeliveryReadEntity() {
    }

    private DeliveryReadEntity(final DeliveryId id,
                               final ShipmentId shipmentId,
                               final DeliveryTargetEmbeddable target,
                               final DeliveryStatus status,
                               final DepartmentId originDepartmentId,
                               final DepartmentId destinationDepartmentId,
                               final DepartmentId currentDepartmentId,
                               final DeliveryMethod destinationMethod,
                               final Integer stepCount,
                               final LocalDateTime createdAt,
                               final LocalDateTime closedAt,
                               final SupplierId supplierId,
                               final DeliveryStepStatus lastStepStatus,
                               final DeliveryAttemptResult attemptResult,
                               final Instant lastEventAt) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.target = target;
        this.status = status;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.currentDepartmentId = currentDepartmentId;
        this.destinationMethod = destinationMethod;
        this.stepCount = stepCount;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.supplierId = supplierId;
        this.lastStepStatus = lastStepStatus;
        this.attemptResult = attemptResult;
        this.lastEventAt = lastEventAt;
    }

    public boolean isNewerThan(final Instant occurredAt) {
        return lastEventAt != null && lastEventAt.isAfter(occurredAt);
    }

    public DeliveryId getId() { return id; }
    public ShipmentId getShipmentId() { return shipmentId; }
    public DeliveryTargetEmbeddable getTarget() { return target; }
    public DeliveryStatus getStatus() { return status; }
    public DepartmentId getOriginDepartmentId() { return originDepartmentId; }
    public DepartmentId getDestinationDepartmentId() { return destinationDepartmentId; }
    public DepartmentId getCurrentDepartmentId() { return currentDepartmentId; }
    public DeliveryMethod getDestinationMethod() { return destinationMethod; }
    public Integer getStepCount() { return stepCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public SupplierId getSupplierId() { return supplierId; }
    public DeliveryStepStatus getLastStepStatus() { return lastStepStatus; }
    public DeliveryAttemptResult getAttemptResult() { return attemptResult; }

    public static DeliveryReadEntityBuilder builder() {
        return new DeliveryReadEntityBuilder();
    }

    public static class DeliveryReadEntityBuilder {

        private DeliveryId id;
        private ShipmentId shipmentId;
        private DeliveryTargetEmbeddable target;
        private DeliveryStatus status;
        private DepartmentId originDepartmentId;
        private DepartmentId destinationDepartmentId;
        private DepartmentId currentDepartmentId;
        private DeliveryMethod destinationMethod;
        private Integer stepCount;
        private LocalDateTime createdAt;
        private LocalDateTime closedAt;
        private SupplierId supplierId;
        private DeliveryStepStatus lastStepStatus;
        private DeliveryAttemptResult attemptResult;
        private Instant lastEventAt;

        DeliveryReadEntityBuilder() {
        }

        public DeliveryReadEntityBuilder id(final DeliveryId id) {
            this.id = id;
            return this;
        }

        public DeliveryReadEntityBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryReadEntityBuilder target(final DeliveryTargetEmbeddable target) {
            this.target = target;
            return this;
        }

        public DeliveryReadEntityBuilder status(final DeliveryStatus status) {
            this.status = status;
            return this;
        }

        public DeliveryReadEntityBuilder originDepartmentId(final DepartmentId originDepartmentId) {
            this.originDepartmentId = originDepartmentId;
            return this;
        }

        public DeliveryReadEntityBuilder destinationDepartmentId(final DepartmentId destinationDepartmentId) {
            this.destinationDepartmentId = destinationDepartmentId;
            return this;
        }

        public DeliveryReadEntityBuilder currentDepartmentId(final DepartmentId currentDepartmentId) {
            this.currentDepartmentId = currentDepartmentId;
            return this;
        }

        public DeliveryReadEntityBuilder destinationMethod(final DeliveryMethod destinationMethod) {
            this.destinationMethod = destinationMethod;
            return this;
        }

        public DeliveryReadEntityBuilder stepCount(final Integer stepCount) {
            this.stepCount = stepCount;
            return this;
        }

        public DeliveryReadEntityBuilder createdAt(final LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public DeliveryReadEntityBuilder closedAt(final LocalDateTime closedAt) {
            this.closedAt = closedAt;
            return this;
        }

        public DeliveryReadEntityBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public DeliveryReadEntityBuilder lastStepStatus(final DeliveryStepStatus lastStepStatus) {
            this.lastStepStatus = lastStepStatus;
            return this;
        }

        public DeliveryReadEntityBuilder attemptResult(final DeliveryAttemptResult attemptResult) {
            this.attemptResult = attemptResult;
            return this;
        }

        public DeliveryReadEntityBuilder lastEventAt(final Instant lastEventAt) {
            this.lastEventAt = lastEventAt;
            return this;
        }

        public DeliveryReadEntity build() {
            return new DeliveryReadEntity(id, shipmentId, target, status, originDepartmentId, destinationDepartmentId, currentDepartmentId, destinationMethod, stepCount, createdAt, closedAt, supplierId, lastStepStatus, attemptResult, lastEventAt);
        }
    }
}
