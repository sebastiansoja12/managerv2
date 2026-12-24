package com.warehouse.organisationstructure.tenant.application.port.secondary;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

public interface TenantDepartmentNotifyPort {
    void notifyTenantCreated(final TenantSnapshot snapshot, final UserId adminUserId);
}
