package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;

public interface TenantSettingsPort {

    TenantShipmentSettings findShipmentSettings(final TenantId tenantId);

    TenantShipmentSettings updateShipmentSettings(final TenantId tenantId, final TenantShipmentSettings settings);

    TenantShipmentSettings changePayments(final TenantId tenantId, final boolean paymentsEnabled);
}
