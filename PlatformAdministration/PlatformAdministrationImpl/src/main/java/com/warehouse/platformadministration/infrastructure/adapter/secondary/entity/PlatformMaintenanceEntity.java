package com.warehouse.platformadministration.infrastructure.adapter.secondary.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "platform_maintenance")
public class PlatformMaintenanceEntity {

    public static final Long SINGLETON_ID = 1L;

    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "message", length = 500)
    private String message;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public PlatformMaintenanceEntity() {
    }

    public PlatformMaintenanceEntity(final Long id,
                                     final boolean enabled,
                                     final String message,
                                     final String updatedBy,
                                     final Instant updatedAt) {
        this.id = id;
        this.enabled = enabled;
        this.message = message;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getMessage() {
        return message;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setUpdatedBy(final String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public void setUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlatformMaintenanceEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && enabled == other.enabled
                && Objects.equals(message, other.message)
                && Objects.equals(updatedBy, other.updatedBy)
                && Objects.equals(updatedAt, other.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, enabled, message, updatedBy, updatedAt);
    }

    @Override
    public String toString() {
        return "PlatformMaintenanceEntity(id=" + id
                + ", enabled=" + enabled
                + ", message=" + message
                + ", updatedBy=" + updatedBy
                + ", updatedAt=" + updatedAt + ")";
    }
}
