package com.warehouse.reroute.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Table(name = "reroute_token")
@Entity(name = "reroute.RerouteTokenEntity")
public class RerouteTokenEntity {

    @Id
    @Column(name = "id", nullable = false, unique = true, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token", nullable = false, updatable = false)
    private Integer token;

    @Column(name = "created", updatable = false)
    private Instant createdAt;

    @Column(name = "timeout")
    private Instant expiresAt;

    @Column(name = "parcel_id", nullable = false, updatable = false)
    private Long shipmentId;

    @Column(name = "email", nullable = false, updatable = false)
    private String email;

    @Column(name = "failed_attempts", nullable = false)
    private Integer failedAttempts;

    @Column(name = "used_at")
    private Instant usedAt;

    public RerouteTokenEntity() {
    }

    public Long getId() {
        return id;
    }

    public Integer getToken() {
        return token;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public String getEmail() {
        return email;
    }

    public Integer getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getUsedAt() {
        return usedAt;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setToken(final Integer token) {
        this.token = token;
    }

    public void setCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setExpiresAt(final Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setShipmentId(final Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setFailedAttempts(final Integer failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public void setUsedAt(final Instant usedAt) {
        this.usedAt = usedAt;
    }
}
