package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;

public record DeviceVersionRequest(DeviceId deviceId, String version) {
}
