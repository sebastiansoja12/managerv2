package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.BelongsToTenant;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity(name = "delivery.CourierIntakeEntity")
@Table(name = "courier_intakes")
public class CourierIntakeEntity extends BelongsToTenant {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "delivery_step_id", nullable = false))
    private DeliveryStepId stepId;

    @Embedded
    private DeliveryTargetEmbeddable target;

    @Embedded
    private DeliveryCarrierEmbeddable courier;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "accepted_by_user_id"))
    private UserId acceptedBy;

    @Column(name = "brought_at", nullable = false)
    private LocalDateTime broughtAt;

    protected CourierIntakeEntity() {
    }

    public CourierIntakeEntity(final DeliveryStepId stepId,
                               final DeliveryTargetEmbeddable target,
                               final DeliveryCarrierEmbeddable courier,
                               final DepartmentId departmentId,
                               final UserId acceptedBy,
                               final LocalDateTime broughtAt) {
        this.stepId = stepId;
        this.target = target;
        this.courier = courier;
        this.departmentId = departmentId;
        this.acceptedBy = acceptedBy;
        this.broughtAt = broughtAt;
    }

    public DeliveryStepId getStepId() {
        return stepId;
    }

    public DeliveryTargetEmbeddable getTarget() {
        return target;
    }

    public DeliveryCarrierEmbeddable getCourier() {
        return courier;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public UserId getAcceptedBy() {
        return acceptedBy;
    }

    public LocalDateTime getBroughtAt() {
        return broughtAt;
    }
}
