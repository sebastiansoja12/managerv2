package com.warehouse.security.domain.vo;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record UserContext(UserId userId, TenantId tenantId, DepartmentId departmentId) {
}
