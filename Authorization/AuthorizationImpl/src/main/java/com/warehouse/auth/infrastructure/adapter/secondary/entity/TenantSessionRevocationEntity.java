package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "tenant_session_revocations")
public class TenantSessionRevocationEntity {

    @Id
    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "revoked_at", nullable = false)
    private Instant revokedAt;

    public TenantSessionRevocationEntity() {
    }

    public TenantSessionRevocationEntity(final Long tenantId, final Instant revokedAt) {
        this.tenantId = tenantId;
        this.revokedAt = revokedAt;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setTenantId(final Long tenantId) {
        this.tenantId = tenantId;
    }

    public void setRevokedAt(final Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantSessionRevocationEntity other)) {
            return false;
        }
        return Objects.equals(tenantId, other.tenantId)
                && Objects.equals(revokedAt, other.revokedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenantId, revokedAt);
    }

    @Override
    public String toString() {
        return "TenantSessionRevocationEntity(tenantId=" + tenantId
                + ", revokedAt=" + revokedAt + ")";
    }
}
