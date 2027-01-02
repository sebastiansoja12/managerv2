package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;

public record DeviceActiveUpdateCommand(
        DeviceId deviceId,
        Boolean active
) {
}
