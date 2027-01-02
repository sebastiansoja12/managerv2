package com.warehouse.terminal.domain.vo;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.Scanner;

public record DeviceDraft(
        DeviceId deviceId,
        DeviceType deviceType,
        DeviceIdentity identity,
        DeviceHardware hardware,
        DeviceSoftware software,
        DeviceNetwork network,
        DeviceLocation location,
        OwnershipProfile ownership,
        Scanner.ScanType scanType,
        Scanner.ScannerType scannerType
) {
}
