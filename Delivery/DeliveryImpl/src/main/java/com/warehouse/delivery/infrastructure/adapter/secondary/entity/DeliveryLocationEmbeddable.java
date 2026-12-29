package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record DeliveryLocationEmbeddable(
        @Column(name = "location_type")
        @Enumerated(EnumType.STRING)
        DeliveryLocationType type,
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "current_department_id"))
        DepartmentId currentDepartmentId,
        @Embedded
        @AttributeOverride(name = "value", column = @Column(name = "pickup_point_id"))
        PickupPointId pickupPointId) {
}
