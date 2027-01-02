package com.warehouse.terminal.application.port.primary.result;

import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DevicePair;

public record DeviceAccess(Device device, DevicePair devicePair) {
}
