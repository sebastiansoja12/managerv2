package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.model.BelongsToTenant;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity(name = "delivery.DeliveryHistoryEntity")
@Table(name = "delivery_history")
public class DeliveryHistoryEntity extends BelongsToTenant {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "delivery_id", nullable = false)
    private String deliveryId;

    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryHistoryEventType eventType;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "delivery_status")
    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryLifecycleStatus status;

    @Column(name = "origin_department_id")
    private Long originDepartmentId;

    @Column(name = "destination_department_id")
    private Long destinationDepartmentId;

    @Column(name = "pickup_method")
    @Enumerated(EnumType.STRING)
    private PickupMethod pickupMethod;

    @Column(name = "delivery_method")
    @Enumerated(EnumType.STRING)
    private DeliveryMethod method;

    @Column(name = "pickup_point_id")
    private UUID pickupPointId;

    @Column(name = "delivery_pickup_point_id")
    private UUID deliveryPickupPointId;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "signature_required")
    private Boolean signatureRequired;

    @Column(name = "instructions")
    private String instructions;

    @Column(name = "planned_at")
    private LocalDateTime plannedAt;

    @Column(name = "step_count", nullable = false)
    private Integer stepCount;

    @Column(name = "collected_by_supplier_id")
    private Long collectedBySupplierId;

    @Column(name = "collected_by_vehicle_id")
    private Long collectedByVehicleId;

    @Column(name = "collected_at")
    private LocalDateTime collectedAt;

    protected DeliveryHistoryEntity() {
    }

    private DeliveryHistoryEntity(final String deliveryId,
                                  final DeliveryHistoryEventType eventType,
                                  final Instant occurredAt,
                                  final Long userId,
                                  final DeliveryStatus deliveryStatus,
                                  final DeliveryLifecycleStatus status,
                                  final Long originDepartmentId,
                                  final Long destinationDepartmentId,
                                  final PickupMethod pickupMethod,
                                  final DeliveryMethod method,
                                  final UUID pickupPointId,
                                  final UUID deliveryPickupPointId,
                                  final Long supplierId,
                                  final Long vehicleId,
                                  final Boolean signatureRequired,
                                  final String instructions,
                                  final LocalDateTime plannedAt,
                                  final Integer stepCount,
                                  final Long collectedBySupplierId,
                                  final Long collectedByVehicleId,
                                  final LocalDateTime collectedAt) {
        this.id = UUID.randomUUID();
        this.deliveryId = deliveryId;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
        this.userId = userId;
        this.deliveryStatus = deliveryStatus;
        this.status = status;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.pickupMethod = pickupMethod;
        this.method = method;
        this.pickupPointId = pickupPointId;
        this.deliveryPickupPointId = deliveryPickupPointId;
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
        this.signatureRequired = signatureRequired;
        this.instructions = instructions;
        this.plannedAt = plannedAt;
        this.stepCount = stepCount;
        this.collectedBySupplierId = collectedBySupplierId;
        this.collectedByVehicleId = collectedByVehicleId;
        this.collectedAt = collectedAt;
    }

    public UUID getId() { return id; }
    public String getDeliveryId() { return deliveryId; }
    public DeliveryHistoryEventType getEventType() { return eventType; }
    public Instant getOccurredAt() { return occurredAt; }
    public Long getUserId() { return userId; }
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public DeliveryLifecycleStatus getStatus() { return status; }
    public Long getOriginDepartmentId() { return originDepartmentId; }
    public Long getDestinationDepartmentId() { return destinationDepartmentId; }
    public PickupMethod getPickupMethod() { return pickupMethod; }
    public DeliveryMethod getMethod() { return method; }
    public UUID getPickupPointId() { return pickupPointId; }
    public UUID getDeliveryPickupPointId() { return deliveryPickupPointId; }
    public Long getSupplierId() { return supplierId; }
    public Long getVehicleId() { return vehicleId; }
    public Boolean getSignatureRequired() { return signatureRequired; }
    public String getInstructions() { return instructions; }
    public LocalDateTime getPlannedAt() { return plannedAt; }
    public Integer getStepCount() { return stepCount; }
    public Long getCollectedBySupplierId() { return collectedBySupplierId; }
    public Long getCollectedByVehicleId() { return collectedByVehicleId; }
    public LocalDateTime getCollectedAt() { return collectedAt; }

    public static DeliveryHistoryEntityBuilder builder() {
        return new DeliveryHistoryEntityBuilder();
    }

    public static class DeliveryHistoryEntityBuilder {

        private String deliveryId;
        private DeliveryHistoryEventType eventType;
        private Instant occurredAt;
        private Long userId;
        private DeliveryStatus deliveryStatus;
        private DeliveryLifecycleStatus status;
        private Long originDepartmentId;
        private Long destinationDepartmentId;
        private PickupMethod pickupMethod;
        private DeliveryMethod method;
        private UUID pickupPointId;
        private UUID deliveryPickupPointId;
        private Long supplierId;
        private Long vehicleId;
        private Boolean signatureRequired;
        private String instructions;
        private LocalDateTime plannedAt;
        private Integer stepCount;
        private Long collectedBySupplierId;
        private Long collectedByVehicleId;
        private LocalDateTime collectedAt;

        DeliveryHistoryEntityBuilder() {
        }

        public DeliveryHistoryEntityBuilder deliveryId(final String deliveryId) {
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

        public DeliveryHistoryEntityBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        public DeliveryHistoryEntityBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryHistoryEntityBuilder status(final DeliveryLifecycleStatus status) {
            this.status = status;
            return this;
        }

        public DeliveryHistoryEntityBuilder originDepartmentId(final Long originDepartmentId) {
            this.originDepartmentId = originDepartmentId;
            return this;
        }

        public DeliveryHistoryEntityBuilder destinationDepartmentId(final Long destinationDepartmentId) {
            this.destinationDepartmentId = destinationDepartmentId;
            return this;
        }

        public DeliveryHistoryEntityBuilder pickupMethod(final PickupMethod pickupMethod) {
            this.pickupMethod = pickupMethod;
            return this;
        }

        public DeliveryHistoryEntityBuilder method(final DeliveryMethod method) {
            this.method = method;
            return this;
        }

        public DeliveryHistoryEntityBuilder pickupPointId(final UUID pickupPointId) {
            this.pickupPointId = pickupPointId;
            return this;
        }

        public DeliveryHistoryEntityBuilder deliveryPickupPointId(final UUID deliveryPickupPointId) {
            this.deliveryPickupPointId = deliveryPickupPointId;
            return this;
        }

        public DeliveryHistoryEntityBuilder supplierId(final Long supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public DeliveryHistoryEntityBuilder vehicleId(final Long vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public DeliveryHistoryEntityBuilder signatureRequired(final Boolean signatureRequired) {
            this.signatureRequired = signatureRequired;
            return this;
        }

        public DeliveryHistoryEntityBuilder instructions(final String instructions) {
            this.instructions = instructions;
            return this;
        }

        public DeliveryHistoryEntityBuilder plannedAt(final LocalDateTime plannedAt) {
            this.plannedAt = plannedAt;
            return this;
        }

        public DeliveryHistoryEntityBuilder stepCount(final Integer stepCount) {
            this.stepCount = stepCount;
            return this;
        }

        public DeliveryHistoryEntityBuilder collectedBySupplierId(final Long collectedBySupplierId) {
            this.collectedBySupplierId = collectedBySupplierId;
            return this;
        }

        public DeliveryHistoryEntityBuilder collectedByVehicleId(final Long collectedByVehicleId) {
            this.collectedByVehicleId = collectedByVehicleId;
            return this;
        }

        public DeliveryHistoryEntityBuilder collectedAt(final LocalDateTime collectedAt) {
            this.collectedAt = collectedAt;
            return this;
        }

        public DeliveryHistoryEntity build() {
            return new DeliveryHistoryEntity(deliveryId, eventType, occurredAt, userId, deliveryStatus, status, originDepartmentId, destinationDepartmentId, pickupMethod, method, pickupPointId, deliveryPickupPointId, supplierId, vehicleId, signatureRequired, instructions, plannedAt, stepCount, collectedBySupplierId, collectedByVehicleId, collectedAt);
        }
    }
}
