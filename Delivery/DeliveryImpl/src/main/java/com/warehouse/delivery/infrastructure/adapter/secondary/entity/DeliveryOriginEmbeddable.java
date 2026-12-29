package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record DeliveryOriginEmbeddable(
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "origin_department_id"))
        DepartmentId departmentId,
        @Column(name = "origin_method")
        @Enumerated(EnumType.STRING)
        PickupMethod method,
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "origin_pickup_point_id"))
        PickupPointId pickupPointId) {
}
