package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;

import java.util.Optional;

public interface TenantShipmentSettingsServicePort {

    Optional<TenantShipmentSettings> find(final TenantScope tenantScope);

    TenantShipmentSettings update(final TenantScope tenantScope, final TenantShipmentSettings settings);

    TenantShipmentSettings updatePaymentsEnabled(final TenantScope tenantScope, final boolean paymentsEnabled);
}
