package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.secondary.OperatorDeviceServicePort;
import com.warehouse.platformadministration.application.port.secondary.OperatorServicePort;
import com.warehouse.platformadministration.application.port.secondary.OperatorUserServicePort;
import com.warehouse.platformadministration.domain.exception.OperatorNotFoundException;
import com.warehouse.platformadministration.domain.vo.OperatorApiKey;
import com.warehouse.platformadministration.domain.vo.OperatorDevice;
import com.warehouse.platformadministration.domain.vo.OperatorScope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

public class OperatorDevicePortImpl implements OperatorDevicePort {

    private static final Logger log = LoggerFactory.getLogger(OperatorDevicePortImpl.class);

    static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "BLOCKED");

    private final OperatorServicePort operatorServicePort;

    private final OperatorDeviceServicePort operatorDeviceServicePort;

    private final OperatorUserServicePort operatorUserServicePort;

    public OperatorDevicePortImpl(final OperatorServicePort operatorServicePort,
                                  final OperatorDeviceServicePort operatorDeviceServicePort,
                                  final OperatorUserServicePort operatorUserServicePort) {
        this.operatorServicePort = operatorServicePort;
        this.operatorDeviceServicePort = operatorDeviceServicePort;
        this.operatorUserServicePort = operatorUserServicePort;
    }

    @Override
    public List<OperatorDevice> findDevices(final TenantId operatorId) {
        return operatorDeviceServicePort.findAll(scope(operatorId));
    }

    @Override
    public void revokeDevice(final TenantId operatorId, final String deviceId) {
        requireDeviceId(deviceId);
        if (!operatorDeviceServicePort.revoke(scope(operatorId), deviceId)) {
            throw new IllegalStateException("Device " + deviceId + " is not paired");
        }
        log.info("Platform owner revoked pairing of device {} for operator {}", deviceId, operatorId.value());
    }

    @Override
    public void changeDeviceStatus(final TenantId operatorId, final String deviceId, final String status) {
        requireDeviceId(deviceId);
        if (status == null || !ALLOWED_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Device status must be one of " + ALLOWED_STATUSES);
        }
        operatorDeviceServicePort.changeStatus(scope(operatorId), deviceId, status);
        log.info("Platform owner changed device {} of operator {} to {}", deviceId, operatorId.value(), status);
    }

    @Override
    public List<OperatorApiKey> findApiKeys(final TenantId operatorId) {
        return operatorUserServicePort.findApiKeys(scope(operatorId));
    }

    @Override
    public void revokeApiKey(final TenantId operatorId, final UserId userId) {
        operatorUserServicePort.revokeApiKey(scope(operatorId), userId);
        log.info("Platform owner revoked API key of user {} for operator {}", userId.value(), operatorId.value());
    }

    private void requireDeviceId(final String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device identifier is required");
        }
    }

    private OperatorScope scope(final TenantId operatorId) {
        return operatorServicePort.findScope(operatorId)
                .orElseThrow(() -> new OperatorNotFoundException(operatorId));
    }
}
