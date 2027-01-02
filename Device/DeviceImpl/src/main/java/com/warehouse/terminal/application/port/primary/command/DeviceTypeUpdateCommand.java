package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;

public record DeviceTypeUpdateCommand(
        DeviceId deviceId,
        DeviceType deviceType
) {
}
