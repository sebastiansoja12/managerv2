package com.warehouse.commonassets.event.integration.context;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public interface TenantAwareEvent {

    TenantId tenantId();

    DepartmentId departmentId();

    UserId userId();

    void assignTenantId(final TenantId tenantId);

    void assignTenantContext(final TenantId tenantId, final UserId userId, final DepartmentId departmentId);
}
