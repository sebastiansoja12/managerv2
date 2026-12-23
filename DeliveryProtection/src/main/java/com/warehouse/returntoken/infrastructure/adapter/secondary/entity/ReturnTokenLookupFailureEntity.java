package com.warehouse.returntoken.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenLookupFailureId;
import com.warehouse.deliveryprotection.identificator.UserId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "return_token_lookup_failures")
public class ReturnTokenLookupFailureEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id"))
    private ReturnTokenLookupFailureId id;

    @AttributeOverride(name = "value", column = @Column(name = "user_id", nullable = false))
    private UserId userId;

    @AttributeOverride(name = "value", column = @Column(name = "device_id"))
    private DeviceId deviceId;

    @AttributeOverride(name = "value", column = @Column(name = "tenant_id", nullable = false))
    private TenantId tenantId;

    @Column(name = "failed_at", nullable = false)
    private Instant failedAt;

    protected ReturnTokenLookupFailureEntity() {
    }

    public ReturnTokenLookupFailureEntity(final ReturnTokenLookupFailureId id, final UserId userId,
                                          final DeviceId deviceId, final TenantId tenantId,
                                          final Instant failedAt) {
        this.id = id;
        this.userId = userId;
        this.deviceId = deviceId;
        this.tenantId = tenantId;
        this.failedAt = failedAt;
    }
}
