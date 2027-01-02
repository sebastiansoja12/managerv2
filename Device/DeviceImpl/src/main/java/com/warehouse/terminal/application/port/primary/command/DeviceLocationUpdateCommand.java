package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.vo.DeviceLocation;

public record DeviceLocationUpdateCommand(
        DeviceId deviceId,
        DeviceLocation location
) {
}
