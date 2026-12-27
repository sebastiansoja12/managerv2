package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.*;
import com.warehouse.commonassets.model.BelongsToTenant;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "delivery.DeliveryEntity")
@Table(name = "delivery")
public class DeliveryEntity extends BelongsToTenant {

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

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
    private SupplierId supplierId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "vehicle_id"))
    private VehicleId vehicleId;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    @Column(name = "delivery_status", nullable = false)
    private DeliveryStatusColumn deliveryStatus;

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

    @Column(name = "pickup_method")
    @Enumerated(EnumType.STRING)
    private PickupMethod pickupMethod;

    @Column(name = "delivery_method")
    @Enumerated(EnumType.STRING)
    private DeliveryMethod method;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "pickup_point_id"))
    private PickupPointId pickupPointId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "delivery_pickup_point_id"))
    private PickupPointId deliveryPickupPointId;

    @Column(name = "signature_required", nullable = false)
    private Boolean signatureRequired;

    @Column(name = "delivery_instructions", length = 1000)
    private String instructions;

    @Column(name = "planned_delivery_at")
    private LocalDateTime plannedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "current_department_since")
    private LocalDateTime currentDepartmentSince;

    @Column(name = "current_department_accepted_at")
    private LocalDateTime currentDepartmentAcceptedAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "collected_by_supplier_id"))
    private SupplierId collectedBySupplierId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "collected_by_vehicle_id"))
    private VehicleId collectedByVehicleId;

    @Column(name = "collected_at")
    private LocalDateTime collectedAt;

    @Column(name = "collection_released_at")
    private LocalDateTime collectionReleasedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "token")
    private String token;

    @Column(name = "replaced_by_delivery_id")
    private String replacedByDeliveryId;

    @BatchSize(size = 50)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "delivery_id", referencedColumnName = "id", nullable = false)
    @OrderBy("stepNumber ASC")
    private List<DeliveryStepEntity> deliverySteps;

    protected DeliveryEntity() {
    }

    private DeliveryEntity(final DeliveryId id,
                           final ShipmentId shipmentId,
                           final DeliveryTargetType targetType,
                           final String targetId,
                           final DeliveryType type,
                           final SupplierId supplierId,
                           final VehicleId vehicleId,
                           final LocalDateTime created,
                           final DeliveryStatusColumn deliveryStatus,
                           final DeliveryLifecycleStatus status,
                           final DepartmentId originDepartmentId,
                           final DepartmentId destinationDepartmentId,
                           final DepartmentId currentDepartmentId,
                           final PickupMethod pickupMethod,
                           final DeliveryMethod method,
                           final PickupPointId pickupPointId,
                           final PickupPointId deliveryPickupPointId,
                           final Boolean signatureRequired,
                           final String instructions,
                           final LocalDateTime plannedAt,
                           final LocalDateTime deliveredAt,
                           final LocalDateTime currentDepartmentSince,
                           final LocalDateTime currentDepartmentAcceptedAt,
                           final SupplierId collectedBySupplierId,
                           final VehicleId collectedByVehicleId,
                           final LocalDateTime collectedAt,
                           final LocalDateTime collectionReleasedAt,
                           final String token,
                           final String replacedByDeliveryId,
                           final List<DeliveryStepEntity> deliverySteps,
                           final Long version) {
        this.id = id == null ? DeliveryId.generate() : id;
        this.shipmentId = shipmentId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.type = type;
        this.supplierId = supplierId;
        this.vehicleId = vehicleId;
        this.created = created;
        this.deliveryStatus = deliveryStatus;
        this.status = status;
        this.originDepartmentId = originDepartmentId;
        this.destinationDepartmentId = destinationDepartmentId;
        this.currentDepartmentId = currentDepartmentId;
        this.pickupMethod = pickupMethod;
        this.method = method;
        this.pickupPointId = pickupPointId;
        this.deliveryPickupPointId = deliveryPickupPointId;
        this.signatureRequired = signatureRequired;
        this.instructions = instructions;
        this.plannedAt = plannedAt;
        this.deliveredAt = deliveredAt;
        this.currentDepartmentSince = currentDepartmentSince;
        this.currentDepartmentAcceptedAt = currentDepartmentAcceptedAt;
        this.collectedBySupplierId = collectedBySupplierId;
        this.collectedByVehicleId = collectedByVehicleId;
        this.collectedAt = collectedAt;
        this.collectionReleasedAt = collectionReleasedAt;
        this.token = token;
        this.replacedByDeliveryId = replacedByDeliveryId;
        this.deliverySteps = deliverySteps == null ? new ArrayList<>() : new ArrayList<>(deliverySteps);
        this.version = version;
    }

    public DeliveryId getId() { return id; }
    public ShipmentId getShipmentId() { return shipmentId; }
    public DeliveryTargetType getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public DeliveryType getType() { return type; }
    public SupplierId getSupplierId() { return supplierId; }
    public VehicleId getVehicleId() { return vehicleId; }
    public LocalDateTime getCreated() { return created; }
    public DeliveryStatusColumn getDeliveryStatus() { return deliveryStatus; }
    public DeliveryLifecycleStatus getStatus() { return status; }
    public DepartmentId getOriginDepartmentId() { return originDepartmentId; }
    public DepartmentId getDestinationDepartmentId() { return destinationDepartmentId; }
    public DepartmentId getCurrentDepartmentId() { return currentDepartmentId; }
    public LocalDateTime getCurrentDepartmentSince() { return currentDepartmentSince; }
    public LocalDateTime getCurrentDepartmentAcceptedAt() { return currentDepartmentAcceptedAt; }
    public SupplierId getCollectedBySupplierId() { return collectedBySupplierId; }
    public VehicleId getCollectedByVehicleId() { return collectedByVehicleId; }
    public LocalDateTime getCollectedAt() { return collectedAt; }
    public LocalDateTime getCollectionReleasedAt() { return collectionReleasedAt; }
    public Long getVersion() { return version; }
    public PickupMethod getPickupMethod() { return pickupMethod; }
    public DeliveryMethod getMethod() { return method; }
    public PickupPointId getPickupPointId() { return pickupPointId; }
    public PickupPointId getDeliveryPickupPointId() { return deliveryPickupPointId; }
    public Boolean getSignatureRequired() { return signatureRequired; }
    public String getInstructions() { return instructions; }
    public LocalDateTime getPlannedAt() { return plannedAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public String getToken() { return token; }
    public String getReplacedByDeliveryId() { return replacedByDeliveryId; }
    public List<DeliveryStepEntity> getDeliverySteps() {
        return deliverySteps == null ? List.of() : List.copyOf(deliverySteps);
    }

    public static DeliveryEntityBuilder builder() {
        return new DeliveryEntityBuilder();
    }

    public DeliveryEntityBuilder toBuilder() {
        return new DeliveryEntityBuilder()
                .id(this.id)
                .shipmentId(this.shipmentId)
                .targetType(this.targetType)
                .targetId(this.targetId)
                .type(this.type)
                .supplierId(this.supplierId)
                .vehicleId(this.vehicleId)
                .created(this.created)
                .deliveryStatus(this.deliveryStatus)
                .status(this.status)
                .originDepartmentId(this.originDepartmentId)
                .destinationDepartmentId(this.destinationDepartmentId)
                .currentDepartmentId(this.currentDepartmentId)
                .pickupMethod(this.pickupMethod)
                .method(this.method)
                .pickupPointId(this.pickupPointId)
                .deliveryPickupPointId(this.deliveryPickupPointId)
                .signatureRequired(this.signatureRequired)
                .instructions(this.instructions)
                .plannedAt(this.plannedAt)
                .deliveredAt(this.deliveredAt)
                .currentDepartmentSince(this.currentDepartmentSince)
                .currentDepartmentAcceptedAt(this.currentDepartmentAcceptedAt)
                .collectedBySupplierId(this.collectedBySupplierId)
                .collectedByVehicleId(this.collectedByVehicleId)
                .collectedAt(this.collectedAt)
                .collectionReleasedAt(this.collectionReleasedAt)
                .token(this.token)
                .replacedByDeliveryId(this.replacedByDeliveryId)
                .deliverySteps(this.deliverySteps)
                .version(this.version);
    }

    public static class DeliveryEntityBuilder {

        private DeliveryId id;
        private ShipmentId shipmentId;
        private DeliveryTargetType targetType;
        private String targetId;
        private DeliveryType type;
        private SupplierId supplierId;
        private VehicleId vehicleId;
        private LocalDateTime created;
        private DeliveryStatusColumn deliveryStatus;
        private DeliveryLifecycleStatus status;
        private DepartmentId originDepartmentId;
        private DepartmentId destinationDepartmentId;
        private DepartmentId currentDepartmentId;
        private PickupMethod pickupMethod;
        private DeliveryMethod method;
        private PickupPointId pickupPointId;
        private PickupPointId deliveryPickupPointId;
        private Boolean signatureRequired;
        private String instructions;
        private LocalDateTime plannedAt;
        private LocalDateTime deliveredAt;
        private LocalDateTime currentDepartmentSince;
        private LocalDateTime currentDepartmentAcceptedAt;
        private SupplierId collectedBySupplierId;
        private VehicleId collectedByVehicleId;
        private LocalDateTime collectedAt;
        private LocalDateTime collectionReleasedAt;
        private String token;
        private String replacedByDeliveryId;
        private List<DeliveryStepEntity> deliverySteps;
        private Long version;

        DeliveryEntityBuilder() {
        }

        public DeliveryEntityBuilder id(final DeliveryId id) {
            this.id = id;
            return this;
        }

        public DeliveryEntityBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryEntityBuilder targetType(final DeliveryTargetType targetType) {
            this.targetType = targetType;
            return this;
        }

        public DeliveryEntityBuilder targetId(final String targetId) {
            this.targetId = targetId;
            return this;
        }

        public DeliveryEntityBuilder type(final DeliveryType type) {
            this.type = type;
            return this;
        }

        public DeliveryEntityBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public DeliveryEntityBuilder vehicleId(final VehicleId vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public DeliveryEntityBuilder created(final LocalDateTime created) {
            this.created = created;
            return this;
        }

        public DeliveryEntityBuilder deliveryStatus(final DeliveryStatusColumn deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryEntityBuilder status(final DeliveryLifecycleStatus status) {
            this.status = status;
            return this;
        }

        public DeliveryEntityBuilder originDepartmentId(final DepartmentId originDepartmentId) {
            this.originDepartmentId = originDepartmentId;
            return this;
        }

        public DeliveryEntityBuilder destinationDepartmentId(final DepartmentId destinationDepartmentId) {
            this.destinationDepartmentId = destinationDepartmentId;
            return this;
        }

        public DeliveryEntityBuilder currentDepartmentId(final DepartmentId currentDepartmentId) {
            this.currentDepartmentId = currentDepartmentId;
            return this;
        }

        public DeliveryEntityBuilder pickupMethod(final PickupMethod pickupMethod) {
            this.pickupMethod = pickupMethod;
            return this;
        }

        public DeliveryEntityBuilder method(final DeliveryMethod method) {
            this.method = method;
            return this;
        }

        public DeliveryEntityBuilder pickupPointId(final PickupPointId pickupPointId) {
            this.pickupPointId = pickupPointId;
            return this;
        }

        public DeliveryEntityBuilder deliveryPickupPointId(final PickupPointId deliveryPickupPointId) {
            this.deliveryPickupPointId = deliveryPickupPointId;
            return this;
        }

        public DeliveryEntityBuilder signatureRequired(final Boolean signatureRequired) {
            this.signatureRequired = signatureRequired;
            return this;
        }

        public DeliveryEntityBuilder instructions(final String instructions) {
            this.instructions = instructions;
            return this;
        }

        public DeliveryEntityBuilder plannedAt(final LocalDateTime plannedAt) {
            this.plannedAt = plannedAt;
            return this;
        }

        public DeliveryEntityBuilder deliveredAt(final LocalDateTime deliveredAt) {
            this.deliveredAt = deliveredAt;
            return this;
        }

        public DeliveryEntityBuilder currentDepartmentSince(final LocalDateTime currentDepartmentSince) {
            this.currentDepartmentSince = currentDepartmentSince;
            return this;
        }

        public DeliveryEntityBuilder currentDepartmentAcceptedAt(final LocalDateTime currentDepartmentAcceptedAt) {
            this.currentDepartmentAcceptedAt = currentDepartmentAcceptedAt;
            return this;
        }

        public DeliveryEntityBuilder collectedBySupplierId(final SupplierId collectedBySupplierId) {
            this.collectedBySupplierId = collectedBySupplierId;
            return this;
        }

        public DeliveryEntityBuilder collectedByVehicleId(final VehicleId collectedByVehicleId) {
            this.collectedByVehicleId = collectedByVehicleId;
            return this;
        }

        public DeliveryEntityBuilder collectedAt(final LocalDateTime collectedAt) {
            this.collectedAt = collectedAt;
            return this;
        }

        public DeliveryEntityBuilder collectionReleasedAt(final LocalDateTime collectionReleasedAt) {
            this.collectionReleasedAt = collectionReleasedAt;
            return this;
        }

        public DeliveryEntityBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public DeliveryEntityBuilder replacedByDeliveryId(final String replacedByDeliveryId) {
            this.replacedByDeliveryId = replacedByDeliveryId;
            return this;
        }

        public DeliveryEntityBuilder deliverySteps(final List<DeliveryStepEntity> deliverySteps) {
            this.deliverySteps = deliverySteps;
            return this;
        }

        public DeliveryEntityBuilder version(final Long version) {
            this.version = version;
            return this;
        }

        public DeliveryEntity build() {
            return new DeliveryEntity(id, shipmentId, targetType, targetId, type, supplierId, vehicleId, created, deliveryStatus, status, originDepartmentId, destinationDepartmentId, currentDepartmentId, pickupMethod, method, pickupPointId, deliveryPickupPointId, signatureRequired, instructions, plannedAt, deliveredAt, currentDepartmentSince, currentDepartmentAcceptedAt, collectedBySupplierId, collectedByVehicleId, collectedAt, collectionReleasedAt, token, replacedByDeliveryId, deliverySteps, version);
        }
    }
}
