package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.vo.DeviceChanges;

public record DeviceUpdateCommand(DeviceId deviceId, DeviceChanges changes) {
}
