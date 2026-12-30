package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import java.time.Instant;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.model.BelongsToTenant;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.List;

@Entity(name = "deliveries.DeliveryEntity")
@Table(name = "deliveries")
public class DeliveryEntity extends BelongsToTenant {

    @EmbeddedId
    @AttributeOverride(name = "id", column = @Column(name = "id", nullable = false))
    private DeliveryId id;

    @Embedded
    private DeliveryTargetEmbeddable target;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    @Column(name = "cancel_reason")
    @Enumerated(EnumType.STRING)
    private DeliveryCancelReason cancelReason;

    @Embedded
    private DeliveryOriginEmbeddable origin;

    @Embedded
    private DeliveryDestinationEmbeddable destination;

    @Column(name = "current_department_since", nullable = false)
    private LocalDateTime currentDepartmentSince;

    @Embedded
    private DeliveryCarrierEmbeddable carrier;

    @Embedded
    private DeliveryCollectionEmbeddable collectedBy;

    @Embedded
    private DeliveryConditionsEmbeddable conditions;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "lifecycle_requested_at")
    private Instant lifecycleRequestedAt;

    @Column(name = "route_requested_at")
    private Instant routeRequestedAt;

    @BatchSize(size = 50)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "delivery_id", referencedColumnName = "id", nullable = false)
    @OrderBy("stepNumber ASC")
    private List<DeliveryStepEntity> deliverySteps;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected DeliveryEntity() {
    }

    public DeliveryEntity(final DeliveryId id,
                          final DeliveryTargetEmbeddable target,
                          final DeliveryStatus status,
                          final DeliveryCancelReason cancelReason,
                          final DeliveryOriginEmbeddable origin,
                          final DeliveryDestinationEmbeddable destination,
                          final LocalDateTime currentDepartmentSince,
                          final DeliveryCarrierEmbeddable carrier,
                          final DeliveryCollectionEmbeddable collectedBy,
                          final DeliveryConditionsEmbeddable conditions,
                          final LocalDateTime createdAt,
                          final LocalDateTime closedAt,
                          final Instant lifecycleRequestedAt,
                          final Instant routeRequestedAt,
                          final List<DeliveryStepEntity> deliverySteps,
                          final Long version) {
        this.id = id;
        this.target = target;
        this.status = status;
        this.cancelReason = cancelReason;
        this.origin = origin;
        this.destination = destination;
        this.currentDepartmentSince = currentDepartmentSince;
        this.carrier = carrier;
        this.collectedBy = collectedBy;
        this.conditions = conditions;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.lifecycleRequestedAt = lifecycleRequestedAt;
        this.routeRequestedAt = routeRequestedAt;
        this.deliverySteps = deliverySteps;
        this.version = version;
    }

    public DeliveryId getId() {
        return id;
    }

    public DeliveryTargetEmbeddable getTarget() {
        return target;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public DeliveryCancelReason getCancelReason() {
        return cancelReason;
    }

    public DeliveryOriginEmbeddable getOrigin() {
        return origin;
    }

    public DeliveryDestinationEmbeddable getDestination() {
        return destination;
    }

    public LocalDateTime getCurrentDepartmentSince() {
        return currentDepartmentSince;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public Instant getLifecycleRequestedAt() {
        return lifecycleRequestedAt;
    }

    public Instant getRouteRequestedAt() {
        return routeRequestedAt;
    }

    public List<DeliveryStepEntity> getDeliverySteps() {
        return deliverySteps;
    }

    public Long getVersion() {
        return version;
    }
}
