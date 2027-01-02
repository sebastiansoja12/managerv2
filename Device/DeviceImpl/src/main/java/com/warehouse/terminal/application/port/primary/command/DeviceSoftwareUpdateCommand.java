package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.vo.DeviceSoftware;

public record DeviceSoftwareUpdateCommand(
        DeviceId deviceId,
        DeviceSoftware software
) {
}
