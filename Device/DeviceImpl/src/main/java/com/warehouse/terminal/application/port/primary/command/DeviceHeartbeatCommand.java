package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.terminal.domain.vo.DevicePairKey;

public record DeviceHeartbeatCommand(DevicePairKey pairKey,
                                     String version,
                                     String manufacturer,
                                     String model,
                                     String osName,
                                     String osVersion) {
}
