package com.warehouse.terminal.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.vo.DeviceActivationCodeId;
import com.warehouse.terminal.domain.vo.DeviceActivationCodeState;

public class DeviceActivationCode {

    private final DeviceActivationCodeId activationCodeId;
    private final DeviceId deviceId;
    private final UserId userId;
    private final TenantId tenantId;
    private final DepartmentCode departmentCode;
    private final String codeHash;
    private final Instant createdAt;
    private final Instant expiresAt;
    private final Instant usedAt;

    DeviceActivationCode(final DeviceActivationCodeId activationCodeId,
                         final DeviceId deviceId,
                         final UserId userId,
                         final TenantId tenantId,
                         final DepartmentCode departmentCode,
                         final String codeHash,
                         final Instant createdAt,
                         final Instant expiresAt,
                         final Instant usedAt) {
        this.activationCodeId = activationCodeId;
        this.deviceId = deviceId;
        this.userId = userId;
        this.tenantId = tenantId;
        this.departmentCode = departmentCode;
        this.codeHash = codeHash;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.usedAt = usedAt;
    }

    public static DeviceActivationCode rehydrate(final DeviceActivationCodeState state) {
        return new DeviceActivationCode(
                state.activationCodeId(),
                state.deviceId(),
                state.userId(),
                state.tenantId(),
                state.departmentCode(),
                state.codeHash(),
                state.createdAt(),
                state.expiresAt(),
                state.usedAt());
    }

    public boolean isUsable(final Instant timestamp) {
        return usedAt == null && timestamp.isBefore(expiresAt);
    }

    public boolean isUserPairing() {
        return deviceId == null && userId != null;
    }

    public DeviceActivationCodeId activationCodeId() {
        return activationCodeId;
    }

    public DeviceId deviceId() {
        return deviceId;
    }

    public UserId userId() {
        return userId;
    }

    public TenantId tenantId() {
        return tenantId;
    }

    public DepartmentCode departmentCode() {
        return departmentCode;
    }

    public String codeHash() {
        return codeHash;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant usedAt() {
        return usedAt;
    }
}
