package com.warehouse.terminal.domain.model.device;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.vo.DeviceHardware;
import com.warehouse.terminal.domain.vo.DeviceIdentity;
import com.warehouse.terminal.domain.vo.DeviceLocation;
import com.warehouse.terminal.domain.vo.DeviceNetwork;
import com.warehouse.terminal.domain.vo.DeviceSoftware;

public class DeviceFactory {

    public Device create(final DeviceId deviceId,
                         final DeviceType deviceType,
                         final DeviceIdentity identity,
                         final DeviceHardware hardware,
                         final DeviceSoftware software,
                         final DeviceNetwork network,
                         final DeviceLocation location,
                         final OwnershipProfile ownership,
                         final Scanner.ScanType scanType,
                         final Scanner.ScannerType scannerType) {
        return switch (deviceType) {
            case TERMINAL -> new Terminal(deviceId, identity, hardware, software, network, location, ownership);
            case SCANNER -> new Scanner(deviceId, identity, hardware, network, ownership, scanType, scannerType);
            default -> new Mobile(deviceId, identity, hardware, software, network, location, ownership);
        };
    }
}
