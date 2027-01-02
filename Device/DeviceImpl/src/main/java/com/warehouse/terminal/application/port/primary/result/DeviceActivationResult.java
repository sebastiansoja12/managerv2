package com.warehouse.terminal.application.port.primary.result;

import java.time.Instant;

import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.vo.DevicePairKey;

public record DeviceActivationResult(Device device, DevicePairKey pairKey, Instant pairKeyExpiresAt) {
}
