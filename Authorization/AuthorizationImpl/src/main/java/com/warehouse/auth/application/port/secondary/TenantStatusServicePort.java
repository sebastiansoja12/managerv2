package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantStatusServicePort {

    boolean isActive(final TenantId tenantId);
}
