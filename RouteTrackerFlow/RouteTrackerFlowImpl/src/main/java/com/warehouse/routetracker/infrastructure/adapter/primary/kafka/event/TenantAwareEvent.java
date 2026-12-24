package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event;

import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public interface TenantAwareEvent {

    TenantId tenantId();

    DepartmentId departmentId();

    UserId userId();

    void assignTenantId(final TenantId tenantId);

    void assignTenantContext(final TenantId tenantId,
                               final UserId userId,
                               final DepartmentId departmentId);
}
