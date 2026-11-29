package com.warehouse.platformadministration.infrastructure.adapter.secondary.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "platform_audit_log")
public class PlatformAuditEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "platform_owner_id", nullable = false)
    private Long platformOwnerId;

    @Column(name = "platform_owner_username", nullable = false)
    private String platformOwnerUsername;

    @Column(name = "operator_id")
    private Long operatorId;

    @Column(name = "impersonated_user_id")
    private Long impersonatedUserId;

    @Column(name = "impersonation", nullable = false)
    private boolean impersonation;

    @Column(name = "http_method", nullable = false, length = 10)
    private String httpMethod;

    @Column(name = "path", nullable = false, length = 500)
    private String path;

    @Column(name = "status_code", nullable = false)
    private int statusCode;

    @Column(name = "success", nullable = false)
    private boolean success;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public PlatformAuditEntryEntity() {
    }

    public PlatformAuditEntryEntity(final Long id,
                                    final Long platformOwnerId,
                                    final String platformOwnerUsername,
                                    final Long operatorId,
                                    final Long impersonatedUserId,
                                    final boolean impersonation,
                                    final String httpMethod,
                                    final String path,
                                    final int statusCode,
                                    final boolean success,
                                    final Instant createdAt) {
        this.id = id;
        this.platformOwnerId = platformOwnerId;
        this.platformOwnerUsername = platformOwnerUsername;
        this.operatorId = operatorId;
        this.impersonatedUserId = impersonatedUserId;
        this.impersonation = impersonation;
        this.httpMethod = httpMethod;
        this.path = path;
        this.statusCode = statusCode;
        this.success = success;
        this.createdAt = createdAt;
    }

    public static PlatformAuditEntryEntityBuilder builder() {
        return new PlatformAuditEntryEntityBuilder();
    }

    public Long getId() {
        return id;
    }

    public Long getPlatformOwnerId() {
        return platformOwnerId;
    }

    public String getPlatformOwnerUsername() {
        return platformOwnerUsername;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public Long getImpersonatedUserId() {
        return impersonatedUserId;
    }

    public boolean isImpersonation() {
        return impersonation;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public String getPath() {
        return path;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isSuccess() {
        return success;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setPlatformOwnerId(final Long platformOwnerId) {
        this.platformOwnerId = platformOwnerId;
    }

    public void setPlatformOwnerUsername(final String platformOwnerUsername) {
        this.platformOwnerUsername = platformOwnerUsername;
    }

    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    public void setImpersonatedUserId(final Long impersonatedUserId) {
        this.impersonatedUserId = impersonatedUserId;
    }

    public void setImpersonation(final boolean impersonation) {
        this.impersonation = impersonation;
    }

    public void setHttpMethod(final String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public void setPath(final String path) {
        this.path = path;
    }

    public void setStatusCode(final int statusCode) {
        this.statusCode = statusCode;
    }

    public void setSuccess(final boolean success) {
        this.success = success;
    }

    public void setCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlatformAuditEntryEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(platformOwnerId, other.platformOwnerId)
                && Objects.equals(platformOwnerUsername, other.platformOwnerUsername)
                && Objects.equals(operatorId, other.operatorId)
                && Objects.equals(impersonatedUserId, other.impersonatedUserId)
                && impersonation == other.impersonation
                && Objects.equals(httpMethod, other.httpMethod)
                && Objects.equals(path, other.path)
                && statusCode == other.statusCode
                && success == other.success
                && Objects.equals(createdAt, other.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, platformOwnerId, platformOwnerUsername, operatorId, impersonatedUserId, impersonation, httpMethod, path, statusCode, success, createdAt);
    }

    @Override
    public String toString() {
        return "PlatformAuditEntryEntity(id=" + id
                + ", platformOwnerId=" + platformOwnerId
                + ", platformOwnerUsername=" + platformOwnerUsername
                + ", operatorId=" + operatorId
                + ", impersonatedUserId=" + impersonatedUserId
                + ", impersonation=" + impersonation
                + ", httpMethod=" + httpMethod
                + ", path=" + path
                + ", statusCode=" + statusCode
                + ", success=" + success
                + ", createdAt=" + createdAt + ")";
    }

    public static class PlatformAuditEntryEntityBuilder {

        private Long id;
        private Long platformOwnerId;
        private String platformOwnerUsername;
        private Long operatorId;
        private Long impersonatedUserId;
        private boolean impersonation;
        private String httpMethod;
        private String path;
        private int statusCode;
        private boolean success;
        private Instant createdAt;

        PlatformAuditEntryEntityBuilder() {
        }

        public PlatformAuditEntryEntityBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public PlatformAuditEntryEntityBuilder platformOwnerId(final Long platformOwnerId) {
            this.platformOwnerId = platformOwnerId;
            return this;
        }

        public PlatformAuditEntryEntityBuilder platformOwnerUsername(final String platformOwnerUsername) {
            this.platformOwnerUsername = platformOwnerUsername;
            return this;
        }

        public PlatformAuditEntryEntityBuilder operatorId(final Long operatorId) {
            this.operatorId = operatorId;
            return this;
        }

        public PlatformAuditEntryEntityBuilder impersonatedUserId(final Long impersonatedUserId) {
            this.impersonatedUserId = impersonatedUserId;
            return this;
        }

        public PlatformAuditEntryEntityBuilder impersonation(final boolean impersonation) {
            this.impersonation = impersonation;
            return this;
        }

        public PlatformAuditEntryEntityBuilder httpMethod(final String httpMethod) {
            this.httpMethod = httpMethod;
            return this;
        }

        public PlatformAuditEntryEntityBuilder path(final String path) {
            this.path = path;
            return this;
        }

        public PlatformAuditEntryEntityBuilder statusCode(final int statusCode) {
            this.statusCode = statusCode;
            return this;
        }

        public PlatformAuditEntryEntityBuilder success(final boolean success) {
            this.success = success;
            return this;
        }

        public PlatformAuditEntryEntityBuilder createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PlatformAuditEntryEntity build() {
            return new PlatformAuditEntryEntity(id, platformOwnerId, platformOwnerUsername, operatorId, impersonatedUserId, impersonation, httpMethod, path, statusCode, success, createdAt);
        }
    }
}
