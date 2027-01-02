package com.warehouse.terminal.infrastructure.adapter.secondary.entity;

import java.time.Instant;
import java.util.Set;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.device.Scanner;

public record DeviceEntityState(
        DeviceId deviceId,
        ExternalId<String> externalDeviceId,
        DeviceType deviceType,
        DeviceStatus status,
        Instant createdAt,
        Instant updatedAt,
        UserId userId,
        DepartmentCode departmentCode,
        String version,
        Instant lastUpdate,
        Boolean active,
        Identity identity,
        Hardware hardware,
        Software software,
        Set<String> installedApps,
        Network network,
        Security security,
        Location location,
        Ownership ownership,
        Scanner.ScanType scanType,
        Scanner.ScannerType scannerType
) {
}
