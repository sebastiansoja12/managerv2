package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.vo.DeviceHardware;

public record DeviceHardwareUpdateCommand(
        DeviceId deviceId,
        DeviceHardware hardware
) {
}
