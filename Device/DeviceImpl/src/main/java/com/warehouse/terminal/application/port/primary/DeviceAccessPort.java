package com.warehouse.terminal.application.port.primary;

import java.util.List;
import java.util.Optional;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.application.port.primary.result.DeviceAccess;
import com.warehouse.terminal.application.port.primary.result.DeviceAuthentication;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;

public interface DeviceAccessPort {
    Optional<DeviceAuthentication> authenticateByPairKey(final String pairKey);
    List<DeviceAccess> findAllAccess();
    boolean revokeAccess(final DeviceId deviceId);
    void changeStatus(final DeviceId deviceId, final DeviceStatus status);
    int retireAll();
}
