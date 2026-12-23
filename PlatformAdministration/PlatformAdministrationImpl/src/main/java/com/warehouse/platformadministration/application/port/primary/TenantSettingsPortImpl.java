package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TenantSettingsPortImpl implements TenantSettingsPort {

    private static final Logger log = LoggerFactory.getLogger(TenantSettingsPortImpl.class);

    private final TenantServicePort tenantServicePort;

    private final TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort;

    public TenantSettingsPortImpl(final TenantServicePort tenantServicePort,
                                    final TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.tenantShipmentSettingsServicePort = tenantShipmentSettingsServicePort;
    }

    @Override
    public TenantShipmentSettings findShipmentSettings(final TenantId tenantId) {
        return tenantShipmentSettingsServicePort.find(scope(tenantId))
                .orElseThrow(() -> new IllegalStateException("Tenant " + tenantId.value() + " has no configuration"));
    }

    @Override
    public TenantShipmentSettings updateShipmentSettings(final TenantId tenantId,
                                                           final TenantShipmentSettings settings) {
        if (settings == null || settings.values().isEmpty()) {
            throw new IllegalArgumentException("Shipment settings cannot be empty");
        }
        final TenantShipmentSettings updatedSettings = tenantShipmentSettingsServicePort.update(scope(tenantId),
                settings);
        log.info("Platform owner changed shipment settings of tenant {}", tenantId.value());
        return updatedSettings;
    }

    @Override
    public TenantShipmentSettings changePayments(final TenantId tenantId, final boolean paymentsEnabled) {
        final TenantShipmentSettings updatedSettings = tenantShipmentSettingsServicePort.updatePaymentsEnabled(
                scope(tenantId), paymentsEnabled);
        log.info("Platform owner {} payments of tenant {}", paymentsEnabled ? "enabled" : "disabled",
                tenantId.value());
        return updatedSettings;
    }

    private TenantScope scope(final TenantId tenantId) {
        return tenantServicePort.findScope(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }
}
