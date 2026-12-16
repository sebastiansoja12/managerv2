package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import com.warehouse.auth.domain.enumeration.ImpersonationConsentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "impersonation_consents")
public class ImpersonationConsentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operator_id", nullable = false)
    private Long operatorId;

    @Column(name = "platform_owner_id", nullable = false)
    private Long platformOwnerId;

    @Column(name = "platform_owner_username")
    private String platformOwnerUsername;

    @Column(name = "reason", length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ImpersonationConsentStatus status;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "request_expires_at", nullable = false)
    private Instant requestExpiresAt;

    @Column(name = "decided_by")
    private Long decidedBy;

    @Column(name = "decided_by_username")
    private String decidedByUsername;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "access_expires_at")
    private Instant accessExpiresAt;

    public ImpersonationConsentEntity() {
    }

    public ImpersonationConsentEntity(final Long id,
                                      final Long operatorId,
                                      final Long platformOwnerId,
                                      final String platformOwnerUsername,
                                      final String reason,
                                      final ImpersonationConsentStatus status,
                                      final Instant requestedAt,
                                      final Instant requestExpiresAt,
                                      final Long decidedBy,
                                      final String decidedByUsername,
                                      final Instant decidedAt,
                                      final Instant accessExpiresAt) {
        this.id = id;
        this.operatorId = operatorId;
        this.platformOwnerId = platformOwnerId;
        this.platformOwnerUsername = platformOwnerUsername;
        this.reason = reason;
        this.status = status;
        this.requestedAt = requestedAt;
        this.requestExpiresAt = requestExpiresAt;
        this.decidedBy = decidedBy;
        this.decidedByUsername = decidedByUsername;
        this.decidedAt = decidedAt;
        this.accessExpiresAt = accessExpiresAt;
    }

    public Long getId() {
        return id;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public Long getPlatformOwnerId() {
        return platformOwnerId;
    }

    public String getPlatformOwnerUsername() {
        return platformOwnerUsername;
    }

    public String getReason() {
        return reason;
    }

    public ImpersonationConsentStatus getStatus() {
        return status;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getRequestExpiresAt() {
        return requestExpiresAt;
    }

    public Long getDecidedBy() {
        return decidedBy;
    }

    public String getDecidedByUsername() {
        return decidedByUsername;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public Instant getAccessExpiresAt() {
        return accessExpiresAt;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    public void setPlatformOwnerId(final Long platformOwnerId) {
        this.platformOwnerId = platformOwnerId;
    }

    public void setPlatformOwnerUsername(final String platformOwnerUsername) {
        this.platformOwnerUsername = platformOwnerUsername;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setStatus(final ImpersonationConsentStatus status) {
        this.status = status;
    }

    public void setRequestedAt(final Instant requestedAt) {
        this.requestedAt = requestedAt;
    }

    public void setRequestExpiresAt(final Instant requestExpiresAt) {
        this.requestExpiresAt = requestExpiresAt;
    }

    public void setDecidedBy(final Long decidedBy) {
        this.decidedBy = decidedBy;
    }

    public void setDecidedByUsername(final String decidedByUsername) {
        this.decidedByUsername = decidedByUsername;
    }

    public void setDecidedAt(final Instant decidedAt) {
        this.decidedAt = decidedAt;
    }

    public void setAccessExpiresAt(final Instant accessExpiresAt) {
        this.accessExpiresAt = accessExpiresAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ImpersonationConsentEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(operatorId, other.operatorId)
                && Objects.equals(platformOwnerId, other.platformOwnerId)
                && Objects.equals(platformOwnerUsername, other.platformOwnerUsername)
                && Objects.equals(reason, other.reason)
                && Objects.equals(status, other.status)
                && Objects.equals(requestedAt, other.requestedAt)
                && Objects.equals(requestExpiresAt, other.requestExpiresAt)
                && Objects.equals(decidedBy, other.decidedBy)
                && Objects.equals(decidedByUsername, other.decidedByUsername)
                && Objects.equals(decidedAt, other.decidedAt)
                && Objects.equals(accessExpiresAt, other.accessExpiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, operatorId, platformOwnerId, platformOwnerUsername, reason, status, requestedAt, requestExpiresAt, decidedBy, decidedByUsername, decidedAt, accessExpiresAt);
    }

    @Override
    public String toString() {
        return "ImpersonationConsentEntity(id=" + id
                + ", operatorId=" + operatorId
                + ", platformOwnerId=" + platformOwnerId
                + ", platformOwnerUsername=" + platformOwnerUsername
                + ", reason=" + reason
                + ", status=" + status
                + ", requestedAt=" + requestedAt
                + ", requestExpiresAt=" + requestExpiresAt
                + ", decidedBy=" + decidedBy
                + ", decidedByUsername=" + decidedByUsername
                + ", decidedAt=" + decidedAt
                + ", accessExpiresAt=" + accessExpiresAt + ")";
    }
}
