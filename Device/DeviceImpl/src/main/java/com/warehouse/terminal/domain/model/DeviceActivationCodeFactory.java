package com.warehouse.terminal.domain.model;

import java.time.Duration;
import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.vo.DeviceActivationCodeId;

public class DeviceActivationCodeFactory {

    public DeviceActivationCode issueForDevice(final DeviceId deviceId,
                                               final String codeHash,
                                               final Instant timestamp,
                                               final Duration validity) {
        return new DeviceActivationCode(DeviceActivationCodeId.generate(), deviceId, null, null, null, codeHash,
                timestamp, timestamp.plus(validity), null);
    }

    public DeviceActivationCode issueForUser(final UserId userId,
                                             final TenantId tenantId,
                                             final DepartmentCode departmentCode,
                                             final String codeHash,
                                             final Instant timestamp,
                                             final Duration validity) {
        return new DeviceActivationCode(DeviceActivationCodeId.generate(), null, userId, tenantId, departmentCode,
                codeHash, timestamp, timestamp.plus(validity), null);
    }
}
