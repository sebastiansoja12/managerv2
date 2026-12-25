package com.warehouse.routetracker.application.port.secondary;

import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public interface CurrentUserServicePort {

    UserId getCurrentUserId();

    TenantId getCurrentTenantId();

    DepartmentId getCurrentDepartmentId();
}
