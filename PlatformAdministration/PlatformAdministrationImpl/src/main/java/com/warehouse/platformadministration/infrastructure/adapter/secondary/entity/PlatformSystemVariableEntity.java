package com.warehouse.platformadministration.infrastructure.adapter.secondary.entity;

import com.warehouse.eventoutbox.system.SystemVariableKey;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "platform_system_variable")
public class PlatformSystemVariableEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "variable_key", nullable = false, length = 128))
    private SystemVariableKey key;

    @Column(name = "variable_value", nullable = false, length = 500)
    private String value;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PlatformSystemVariableEntity() {
    }

    public PlatformSystemVariableEntity(final SystemVariableKey key,
                                        final String value,
                                        final String updatedBy,
                                        final Instant updatedAt) {
        this.key = key;
        this.value = value;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
    }

    public SystemVariableKey getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
