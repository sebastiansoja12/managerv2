package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDateTime;

@Embeddable
public record DeliveryConditionsEmbeddable(
        @Column(name = "signature_required", nullable = false)
        Boolean signatureRequired,
        @Column(name = "instructions", length = 1000)
        String instructions,
        @Column(name = "planned_at")
        LocalDateTime plannedAt) {
}
