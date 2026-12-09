package com.warehouse.returning.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.returning.domain.vo.ReturnRequestCodeId;
import com.warehouse.returning.domain.vo.ReturnRequestCodeState;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity(name = "returning.ReturnRequestCodeEntity")
@Table(name = "return_request_code")
public class ReturnRequestCodeEntity extends BelongsToOperator {

    @EmbeddedId
    private ReturnRequestCodeId returnRequestCodeId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id", nullable = false))
    private ShipmentId shipmentId;

    @Column(name = "code", nullable = false, length = 6)
    private String code;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "used_at")
    private Instant usedAt;

    protected ReturnRequestCodeEntity() {
    }

    public ReturnRequestCodeEntity(final ReturnRequestCodeState state) {
        this.returnRequestCodeId = state.returnRequestCodeId();
        this.shipmentId = state.shipmentId();
        this.code = state.value().value();
        this.email = state.email();
        this.createdAt = state.createdAt();
        this.expiresAt = state.expiresAt();
        this.failedAttempts = state.failedAttempts();
        this.usedAt = state.usedAt();
        assignOperator(state.operatorId());
    }

    public ReturnRequestCodeState toState() {
        return new ReturnRequestCodeState(returnRequestCodeId, shipmentId, operatorId(),
                new ReturnRequestCodeValue(code), email, createdAt, expiresAt, failedAttempts, usedAt);
    }
}
