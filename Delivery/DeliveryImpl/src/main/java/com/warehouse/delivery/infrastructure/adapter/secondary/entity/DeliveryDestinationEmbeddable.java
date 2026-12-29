package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record DeliveryDestinationEmbeddable(
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "destination_department_id"))
        DepartmentId departmentId,
        @Column(name = "destination_method", nullable = false)
        @Enumerated(EnumType.STRING)
        DeliveryMethod method,
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "destination_pickup_point_id"))
        PickupPointId pickupPointId) {
}
