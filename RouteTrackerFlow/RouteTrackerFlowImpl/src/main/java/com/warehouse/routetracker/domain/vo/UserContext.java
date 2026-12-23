package com.warehouse.routetracker.domain.vo;

import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public record UserContext(UserId userId, TenantId tenantId, DepartmentId departmentId) {
}
