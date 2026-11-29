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
@Table(name = "operator_data_erasures")
public class OperatorDataErasureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operator_id", nullable = false)
    private Long operatorId;

    @Column(name = "requested_by", nullable = false)
    private String requestedBy;

    @Column(name = "executed_at", nullable = false)
    private Instant executedAt;

    @Column(name = "users_anonymized", nullable = false)
    private int usersAnonymized;

    @Column(name = "couriers_anonymized", nullable = false)
    private int couriersAnonymized;

    @Column(name = "devices_retired", nullable = false)
    private int devicesRetired;

    public OperatorDataErasureEntity() {
    }

    public OperatorDataErasureEntity(final Long id,
                                     final Long operatorId,
                                     final String requestedBy,
                                     final Instant executedAt,
                                     final int usersAnonymized,
                                     final int couriersAnonymized,
                                     final int devicesRetired) {
        this.id = id;
        this.operatorId = operatorId;
        this.requestedBy = requestedBy;
        this.executedAt = executedAt;
        this.usersAnonymized = usersAnonymized;
        this.couriersAnonymized = couriersAnonymized;
        this.devicesRetired = devicesRetired;
    }

    public Long getId() {
        return id;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public Instant getExecutedAt() {
        return executedAt;
    }

    public int getUsersAnonymized() {
        return usersAnonymized;
    }

    public int getCouriersAnonymized() {
        return couriersAnonymized;
    }

    public int getDevicesRetired() {
        return devicesRetired;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    public void setRequestedBy(final String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public void setExecutedAt(final Instant executedAt) {
        this.executedAt = executedAt;
    }

    public void setUsersAnonymized(final int usersAnonymized) {
        this.usersAnonymized = usersAnonymized;
    }

    public void setCouriersAnonymized(final int couriersAnonymized) {
        this.couriersAnonymized = couriersAnonymized;
    }

    public void setDevicesRetired(final int devicesRetired) {
        this.devicesRetired = devicesRetired;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OperatorDataErasureEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(operatorId, other.operatorId)
                && Objects.equals(requestedBy, other.requestedBy)
                && Objects.equals(executedAt, other.executedAt)
                && usersAnonymized == other.usersAnonymized
                && couriersAnonymized == other.couriersAnonymized
                && devicesRetired == other.devicesRetired;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, operatorId, requestedBy, executedAt, usersAnonymized, couriersAnonymized, devicesRetired);
    }

    @Override
    public String toString() {
        return "OperatorDataErasureEntity(id=" + id
                + ", operatorId=" + operatorId
                + ", requestedBy=" + requestedBy
                + ", executedAt=" + executedAt
                + ", usersAnonymized=" + usersAnonymized
                + ", couriersAnonymized=" + couriersAnonymized
                + ", devicesRetired=" + devicesRetired + ")";
    }
}
