package com.warehouse.terminal.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.vo.DevicePairId;

public class DevicePairFactory {

    public DevicePair create(final DevicePairId devicePairId,
                             final DeviceId deviceId,
                             final String pairKeyHash,
                             final Instant pairKeyExpiresAt) {
        return new DevicePair(devicePairId, deviceId, pairKeyHash, pairKeyExpiresAt);
    }
}
