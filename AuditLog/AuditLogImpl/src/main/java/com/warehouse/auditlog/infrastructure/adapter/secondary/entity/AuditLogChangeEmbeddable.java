package com.warehouse.auditlog.infrastructure.adapter.secondary.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class AuditLogChangeEmbeddable {

    @Column(name = "field", nullable = false, length = 120)
    private String field;

    @Column(name = "previous_value", length = 1000)
    private String previousValue;

    @Column(name = "current_value", length = 1000)
    private String currentValue;

    public AuditLogChangeEmbeddable() {
    }

    public AuditLogChangeEmbeddable(final String field,
                                    final String previousValue,
                                    final String currentValue) {
        this.field = field;
        this.previousValue = previousValue;
        this.currentValue = currentValue;
    }

    public String getField() {
        return field;
    }

    public String getPreviousValue() {
        return previousValue;
    }

    public String getCurrentValue() {
        return currentValue;
    }

    public void setField(final String field) {
        this.field = field;
    }

    public void setPreviousValue(final String previousValue) {
        this.previousValue = previousValue;
    }

    public void setCurrentValue(final String currentValue) {
        this.currentValue = currentValue;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuditLogChangeEmbeddable other)) {
            return false;
        }
        return Objects.equals(field, other.field)
                && Objects.equals(previousValue, other.previousValue)
                && Objects.equals(currentValue, other.currentValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(field, previousValue, currentValue);
    }

    @Override
    public String toString() {
        return "AuditLogChangeEmbeddable(field=" + field
                + ", previousValue=" + previousValue
                + ", currentValue=" + currentValue + ")";
    }
}
