package com.warehouse.terminal.application.port.primary.result;

import java.time.Instant;

public record DeviceHeartbeatResult(boolean updateRequired, Instant operatorSessionExpiresAt) {
}
