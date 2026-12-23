package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorStatusServicePort {

    boolean isActive(final TenantId operatorId);
}
