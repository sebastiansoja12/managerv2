package com.warehouse.terminal.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;

public record DevicePairState(
        DevicePairId devicePairId,
        DeviceId deviceId,
        boolean paired,
        Instant loginTime,
        String errorDescription,
        String pairKey,
        Instant pairKeyExpiresAt,
        UserId operatorUserId,
        Instant operatorSessionExpiresAt,
        Instant lastSeenAt
) {
}
