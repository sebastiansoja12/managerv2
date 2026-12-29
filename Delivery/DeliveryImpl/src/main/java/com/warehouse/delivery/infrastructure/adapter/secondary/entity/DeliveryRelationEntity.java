package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.model.BelongsToTenant;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity(name = "delivery.DeliveryRelationEntity")
@Table(name = "delivery_relation")
public class DeliveryRelationEntity extends BelongsToTenant {

    @EmbeddedId
    private DeliveryRelationKey id;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected DeliveryRelationEntity() {
    }

    public DeliveryRelationEntity(final DeliveryRelationKey id, final LocalDateTime createdAt) {
        this.id = id;
        this.createdAt = createdAt;
    }

    public DeliveryRelationKey getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
