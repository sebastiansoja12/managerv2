package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record DeliveryTargetEmbeddable(
        @Column(name = "target_type", nullable = false) @Enumerated(EnumType.STRING) DeliveryTargetType type,
        @Column(name = "target_id", nullable = false) String id) {
}
