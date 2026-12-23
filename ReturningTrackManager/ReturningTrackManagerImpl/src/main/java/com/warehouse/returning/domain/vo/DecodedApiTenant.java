package com.warehouse.returning.domain.vo;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;

public record DecodedApiTenant(UserId userId, DepartmentId departmentId, TenantId tenantId, String username) {
}
