package com.warehouse.terminal.domain.vo;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.OwnershipProfile;

public record DeviceChanges(
        DeviceType deviceType,
        Boolean active,
        DeviceStatus status,
        DeviceIdentity identity,
        DeviceHardware hardware,
        DeviceSoftware software,
        DeviceNetwork network,
        SecurityProfile security,
        DeviceLocation location,
        OwnershipProfile ownership,
        UserId userId,
        DepartmentCode departmentCode,
        String version
) {
}
