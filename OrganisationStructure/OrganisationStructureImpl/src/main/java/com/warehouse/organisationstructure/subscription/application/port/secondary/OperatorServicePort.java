package com.warehouse.organisationstructure.subscription.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorServicePort {

    boolean exists(final TenantId operatorId);
}
