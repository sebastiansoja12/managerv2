package com.warehouse.jwtsecurity;

import com.warehouse.jwtsecurity.identificator.DepartmentId;
import com.warehouse.jwtsecurity.identificator.TenantId;
import com.warehouse.jwtsecurity.identificator.UserId;
import com.warehouse.jwtsecurity.identificator.Username;

public record AccessTokenClaims(UserId userId, TenantId tenantId, DepartmentId departmentId, Username username) {
}
