package com.warehouse.terminal.application.port.primary.result;

import java.time.Instant;

import com.warehouse.terminal.domain.model.Device;

public record DeviceOperatorSessionResult(Device device, Instant sessionExpiresAt) {
}
