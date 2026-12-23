package com.warehouse.commonassets.repository;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record TenantDetails(TenantId operatorId,
                              UserId userId,
                              DepartmentId departmentId) {
}
