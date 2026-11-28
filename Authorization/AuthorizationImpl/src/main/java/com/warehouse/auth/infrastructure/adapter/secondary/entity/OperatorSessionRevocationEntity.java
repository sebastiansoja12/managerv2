package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "operator_session_revocations")
public class OperatorSessionRevocationEntity {

    @Id
    @Column(name = "operator_id", nullable = false)
    private Long operatorId;

    @Column(name = "revoked_at", nullable = false)
    private Instant revokedAt;

    public OperatorSessionRevocationEntity() {
    }

    public OperatorSessionRevocationEntity(final Long operatorId, final Instant revokedAt) {
        this.operatorId = operatorId;
        this.revokedAt = revokedAt;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    public void setRevokedAt(final Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OperatorSessionRevocationEntity other)) {
            return false;
        }
        return Objects.equals(operatorId, other.operatorId)
                && Objects.equals(revokedAt, other.revokedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatorId, revokedAt);
    }

    @Override
    public String toString() {
        return "OperatorSessionRevocationEntity(operatorId=" + operatorId
                + ", revokedAt=" + revokedAt + ")";
    }
}
