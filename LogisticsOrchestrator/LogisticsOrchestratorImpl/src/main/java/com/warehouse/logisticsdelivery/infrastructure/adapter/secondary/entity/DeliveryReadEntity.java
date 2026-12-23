package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryStepOutcome;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity(name = "delivery.DeliveryReadEntity")
@Table(name = "delivery_rd")
public class DeliveryReadEntity extends BelongsToOperator {

    @EmbeddedId
    @AttributeOverride(name = "id", column = @Column(name = "id", nullable = false))
    private DeliveryId id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    @Column(name = "target_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryTargetType targetType;

    @Column(name = "target_id", nullable = false)
    private String targetId;

    @Column(name = "delivery_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryType type;

    @Column(name = "delivery_status")
    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryLifecycleStatus status;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "origin_department_id"))
    private DepartmentId originDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "destination_department_id"))
    private DepartmentId destinationDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "current_department_id"))
    private DepartmentId currentDepartmentId;

    @Column(name = "delivery_method")
    @Enumerated(EnumType.STRING)
    private DeliveryMethod method;

    @Column(name = "step_count", nullable = false)
    private Integer stepCount;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
    private SupplierId supplierId;

    @Column(name = "last_step_status")
    @Enumerated(EnumType.STRING)
    private DeliveryStatus lastStepStatus;

    @Column(name = "last_step_outcome")
    @Enumerated(EnumType.STRING)
    private DeliveryStepOutcome lastStepOutcome;

    @Column(name = "last_event_at")
    private Instant lastEventAt;

    protected DeliveryReadEntity() {
    }

    private DeliveryReadEntity(final DeliveryId id,
                               final ShipmentId shipmentId,
                               final DeliveryTargetType targetType,
                               final String targetId,
                               final DeliveryType type,
                               final DeliveryStatus deliveryStatus,
                               final DeliveryLifecycleStatus status,
                               final DepartmentId originDepartmentId,
                               final DepartmentId destinationDepartmentId,
                               final DepartmentId currentDepartmentId,
                               final DeliveryMethod method,
                               final Integer stepCount,
                               final LocalDateTime created,
                               final LocalDateTime deliveredAt,
                               final SupplierId supplierId,
                               final DeliveryStatus lastStepStatus,
                               final DeliveryStepOutcome lastStepOutcome,
                               final Instant lastEventAt) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.type = type;
        this.deliveryStatus = deliveryStatus;
        this.status = status;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.currentDepartmentId = currentDepartmentId;
        this.method = method;
        this.stepCount = stepCount;
        this.created = created;
        this.deliveredAt = deliveredAt;
        this.supplierId = supplierId;
        this.lastStepStatus = lastStepStatus;
        this.lastStepOutcome = lastStepOutcome;
        this.lastEventAt = lastEventAt;
    }

    public boolean isNewerThan(final Instant occurredAt) {
        return lastEventAt != null && lastEventAt.isAfter(occurredAt);
    }

    public DeliveryId getId() { return id; }
    public ShipmentId getShipmentId() { return shipmentId; }
    public DeliveryTargetType getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public DeliveryType getType() { return type; }
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public DeliveryLifecycleStatus getStatus() { return status; }
    public DepartmentId getOriginDepartmentId() { return originDepartmentId; }
    public DepartmentId getDestinationDepartmentId() { return destinationDepartmentId; }
    public DepartmentId getCurrentDepartmentId() { return currentDepartmentId; }
    public DeliveryMethod getMethod() { return method; }
    public Integer getStepCount() { return stepCount; }
    public LocalDateTime getCreated() { return created; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public SupplierId getSupplierId() { return supplierId; }
    public DeliveryStatus getLastStepStatus() { return lastStepStatus; }
    public DeliveryStepOutcome getLastStepOutcome() { return lastStepOutcome; }

    public static DeliveryReadEntityBuilder builder() {
        return new DeliveryReadEntityBuilder();
    }

    public static class DeliveryReadEntityBuilder {

        private DeliveryId id;
        private ShipmentId shipmentId;
        private DeliveryTargetType targetType;
        private String targetId;
        private DeliveryType type;
        private DeliveryStatus deliveryStatus;
        private DeliveryLifecycleStatus status;
        private DepartmentId originDepartmentId;
        private DepartmentId destinationDepartmentId;
        private DepartmentId currentDepartmentId;
        private DeliveryMethod method;
        private Integer stepCount;
        private LocalDateTime created;
        private LocalDateTime deliveredAt;
        private SupplierId supplierId;
        private DeliveryStatus lastStepStatus;
        private DeliveryStepOutcome lastStepOutcome;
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

        public DeliveryReadEntityBuilder targetType(final DeliveryTargetType targetType) {
            this.targetType = targetType;
            return this;
        }

        public DeliveryReadEntityBuilder targetId(final String targetId) {
            this.targetId = targetId;
            return this;
        }

        public DeliveryReadEntityBuilder type(final DeliveryType type) {
            this.type = type;
            return this;
        }

        public DeliveryReadEntityBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryReadEntityBuilder status(final DeliveryLifecycleStatus status) {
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

        public DeliveryReadEntityBuilder method(final DeliveryMethod method) {
            this.method = method;
            return this;
        }

        public DeliveryReadEntityBuilder stepCount(final Integer stepCount) {
            this.stepCount = stepCount;
            return this;
        }

        public DeliveryReadEntityBuilder created(final LocalDateTime created) {
            this.created = created;
            return this;
        }

        public DeliveryReadEntityBuilder deliveredAt(final LocalDateTime deliveredAt) {
            this.deliveredAt = deliveredAt;
            return this;
        }

        public DeliveryReadEntityBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public DeliveryReadEntityBuilder lastStepStatus(final DeliveryStatus lastStepStatus) {
            this.lastStepStatus = lastStepStatus;
            return this;
        }

        public DeliveryReadEntityBuilder lastStepOutcome(final DeliveryStepOutcome lastStepOutcome) {
            this.lastStepOutcome = lastStepOutcome;
            return this;
        }

        public DeliveryReadEntityBuilder lastEventAt(final Instant lastEventAt) {
            this.lastEventAt = lastEventAt;
            return this;
        }

        public DeliveryReadEntity build() {
            return new DeliveryReadEntity(id, shipmentId, targetType, targetId, type, deliveryStatus, status, originDepartmentId, destinationDepartmentId, currentDepartmentId, method, stepCount, created, deliveredAt, supplierId, lastStepStatus, lastStepOutcome, lastEventAt);
        }
    }
}
