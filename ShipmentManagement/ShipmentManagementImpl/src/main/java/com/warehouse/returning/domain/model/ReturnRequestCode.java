package com.warehouse.returning.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returning.domain.exception.ReturnRequestCodeAttemptsExceededException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeExpiredException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeInvalidException;
import com.warehouse.returning.domain.vo.ReturnRequestCodeId;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestCodeState;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;

public final class ReturnRequestCode {

    private final ReturnRequestCodeId returnRequestCodeId;
    private final ShipmentId shipmentId;
    private final OperatorId operatorId;
    private final ReturnRequestCodeValue value;
    private final String email;
    private final Instant createdAt;
    private Instant expiresAt;
    private int failedAttempts;
    private Instant usedAt;

    private ReturnRequestCode(final ReturnRequestCodeState state) {
        this.returnRequestCodeId = state.returnRequestCodeId();
        this.shipmentId = state.shipmentId();
        this.operatorId = state.operatorId();
        this.value = state.value();
        this.email = state.email();
        this.createdAt = state.createdAt();
        this.expiresAt = state.expiresAt();
        this.failedAttempts = state.failedAttempts();
        this.usedAt = state.usedAt();
    }

    static ReturnRequestCode issue(final ShipmentId shipmentId,
                                   final OperatorId operatorId,
                                   final ReturnRequestCodeValue value,
                                   final String email,
                                   final Instant now,
                                   final Instant expiresAt) {
        return new ReturnRequestCode(new ReturnRequestCodeState(ReturnRequestCodeId.random(), shipmentId,
                operatorId, value, email, now, expiresAt, 0, null));
    }

    public static ReturnRequestCode rehydrate(final ReturnRequestCodeState state) {
        return new ReturnRequestCode(state);
    }

    public boolean isActive(final Instant now) {
        return usedAt == null && expiresAt.isAfter(now);
    }

    public void redeem(final ReturnRequestCodeValue providedValue,
                       final Instant now,
                       final ReturnRequestCodePolicy policy) {
        if (!isActive(now)) {
            throw new ReturnRequestCodeExpiredException();
        }
        if (!value.equals(providedValue)) {
            failedAttempts++;
            if (failedAttempts >= policy.maxFailedAttempts()) {
                expiresAt = now;
                throw new ReturnRequestCodeAttemptsExceededException();
            }
            throw new ReturnRequestCodeInvalidException();
        }
        usedAt = now;
    }

    public void revoke(final Instant now) {
        if (isActive(now)) {
            expiresAt = now;
        }
    }

    public ReturnRequestCodeState state() {
        return new ReturnRequestCodeState(returnRequestCodeId, shipmentId, operatorId, value, email, createdAt,
                expiresAt, failedAttempts, usedAt);
    }
}
