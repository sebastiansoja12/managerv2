package com.warehouse.commonassets.event.integration.context;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public interface TenantAwareEvent {

    TenantId operatorId();

    DepartmentId departmentId();

    UserId userId();

    void assignOperatorId(final TenantId operatorId);

    void assignOperatorContext(final TenantId operatorId, final UserId userId, final DepartmentId departmentId);
}
