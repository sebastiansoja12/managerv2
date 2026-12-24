package com.warehouse.organisationstructure.subscription.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantServicePort {

    boolean exists(final TenantId tenantId);
}
