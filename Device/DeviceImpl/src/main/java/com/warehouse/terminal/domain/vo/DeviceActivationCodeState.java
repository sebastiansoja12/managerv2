package com.warehouse.terminal.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record DeviceActivationCodeState(
        DeviceActivationCodeId activationCodeId,
        DeviceId deviceId,
        UserId userId,
        TenantId tenantId,
        DepartmentCode departmentCode,
        String codeHash,
        Instant createdAt,
        Instant expiresAt,
        Instant usedAt
) {
}
