package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.OperatorShipmentSettings;

public interface OperatorSettingsPort {

    OperatorShipmentSettings findShipmentSettings(final TenantId operatorId);

    OperatorShipmentSettings updateShipmentSettings(final TenantId operatorId, final OperatorShipmentSettings settings);

    OperatorShipmentSettings changePayments(final TenantId operatorId, final boolean paymentsEnabled);
}
