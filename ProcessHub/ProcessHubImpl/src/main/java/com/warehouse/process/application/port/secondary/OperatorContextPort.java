package com.warehouse.process.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorContextPort {

    TenantId getCurrentOperatorId();

    void runAs(final TenantId operatorId, final Runnable operation);
}
