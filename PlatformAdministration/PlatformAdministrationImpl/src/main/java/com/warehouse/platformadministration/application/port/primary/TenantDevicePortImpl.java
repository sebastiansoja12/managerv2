package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.secondary.TenantDeviceServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantApiKey;
import com.warehouse.platformadministration.domain.vo.TenantDevice;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

public class TenantDevicePortImpl implements TenantDevicePort {

    private static final Logger log = LoggerFactory.getLogger(TenantDevicePortImpl.class);

    static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "BLOCKED");

    private final TenantServicePort tenantServicePort;

    private final TenantDeviceServicePort tenantDeviceServicePort;

    private final TenantUserServicePort tenantUserServicePort;

    public TenantDevicePortImpl(final TenantServicePort tenantServicePort,
                                  final TenantDeviceServicePort tenantDeviceServicePort,
                                  final TenantUserServicePort tenantUserServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.tenantDeviceServicePort = tenantDeviceServicePort;
        this.tenantUserServicePort = tenantUserServicePort;
    }

    @Override
    public List<TenantDevice> findDevices(final TenantId tenantId) {
        return tenantDeviceServicePort.findAll(scope(tenantId));
    }

    @Override
    public void revokeDevice(final TenantId tenantId, final String deviceId) {
        requireDeviceId(deviceId);
        if (!tenantDeviceServicePort.revoke(scope(tenantId), deviceId)) {
            throw new IllegalStateException("Device " + deviceId + " is not paired");
        }
        log.info("Platform owner revoked pairing of device {} for tenant {}", deviceId, tenantId.value());
    }

    @Override
    public void changeDeviceStatus(final TenantId tenantId, final String deviceId, final String status) {
        requireDeviceId(deviceId);
        if (status == null || !ALLOWED_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Device status must be one of " + ALLOWED_STATUSES);
        }
        tenantDeviceServicePort.changeStatus(scope(tenantId), deviceId, status);
        log.info("Platform owner changed device {} of tenant {} to {}", deviceId, tenantId.value(), status);
    }

    @Override
    public List<TenantApiKey> findApiKeys(final TenantId tenantId) {
        return tenantUserServicePort.findApiKeys(scope(tenantId));
    }

    @Override
    public void revokeApiKey(final TenantId tenantId, final UserId userId) {
        tenantUserServicePort.revokeApiKey(scope(tenantId), userId);
        log.info("Platform owner revoked API key of user {} for tenant {}", userId.value(), tenantId.value());
    }

    private void requireDeviceId(final String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device identifier is required");
        }
    }

    private TenantScope scope(final TenantId tenantId) {
        return tenantServicePort.findScope(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }
}
