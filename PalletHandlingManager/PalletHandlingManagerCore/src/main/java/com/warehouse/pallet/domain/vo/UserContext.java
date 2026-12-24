package com.warehouse.pallet.domain.vo;

import com.warehouse.pallet.configuration.identificator.DepartmentId;
import com.warehouse.pallet.configuration.identificator.TenantId;

public record UserContext(UserId userId, TenantId tenantId, DepartmentId departmentId) {

    public UserContext {
        if (userId == null || tenantId == null || departmentId == null) {
            throw new IllegalArgumentException("User context requires user, tenant and department");
        }
    }
}
