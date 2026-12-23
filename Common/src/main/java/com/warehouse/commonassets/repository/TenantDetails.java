package com.warehouse.commonassets.repository;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record TenantDetails(TenantId tenantId,
                              UserId userId,
                              DepartmentId departmentId) {
}
