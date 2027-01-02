package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.vo.DevicePairKey;

public record DeviceOperatorSessionCommand(DevicePairKey pairKey, UserId userId) {
}
