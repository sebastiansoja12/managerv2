package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.Username;

public record DeviceUserRequest(DeviceId deviceId, Username username) {
}
