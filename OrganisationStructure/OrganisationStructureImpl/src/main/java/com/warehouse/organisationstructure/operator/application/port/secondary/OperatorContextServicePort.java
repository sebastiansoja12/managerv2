package com.warehouse.organisationstructure.operator.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public interface OperatorContextServicePort {

    void runInContext(final TenantId operatorId, final Runnable operation);

    void runInContext(final TenantId operatorId, final UserId userId, final Runnable operation);
}
