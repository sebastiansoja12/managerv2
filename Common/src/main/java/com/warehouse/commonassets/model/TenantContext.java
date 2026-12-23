package com.warehouse.commonassets.model;

import com.warehouse.commonassets.identificator.TenantId;

public interface TenantContext {
    TenantId operatorId();
    void assignOperator(final TenantId operatorId);
}
