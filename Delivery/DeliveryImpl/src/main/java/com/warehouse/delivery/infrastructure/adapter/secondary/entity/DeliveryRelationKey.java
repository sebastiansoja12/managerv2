package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record DeliveryRelationKey(
        @Embedded
        @AttributeOverride(name = "id", column = @Column(name = "from_delivery_id", nullable = false))
        DeliveryId earlierDeliveryId,

        @Embedded
        @AttributeOverride(name = "id", column = @Column(name = "to_delivery_id", nullable = false))
        DeliveryId laterDeliveryId,

        @Column(name = "reason", nullable = false)
        @Enumerated(EnumType.STRING)
        DeliveryRelationType type) {
}
