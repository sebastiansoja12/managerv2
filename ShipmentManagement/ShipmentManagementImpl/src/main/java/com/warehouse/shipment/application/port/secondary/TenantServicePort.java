package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantServicePort {
    boolean isActive(final TenantId tenantId);
}
