package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event;

import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public abstract class TenantAwareContext implements TenantAwareEvent {

    private UserId userId;
    private DepartmentId departmentId;
    private TenantId tenantId;

    protected TenantAwareContext() {
    }

    protected TenantAwareContext(final UserId userId,
                                   final DepartmentId departmentId,
                                   final TenantId tenantId) {
        this.userId = userId;
        this.departmentId = departmentId;
        this.tenantId = tenantId;
    }

    @Override
    public void assignTenantContext(final TenantId tenantId,
                                      final UserId userId,
                                      final DepartmentId departmentId) {
        this.userId = userId;
        this.departmentId = departmentId;
        this.tenantId = tenantId;
    }

    @Override
    public void assignTenantId(final TenantId tenantId) {
        this.tenantId = tenantId;
    }

    public UserId getUserId() {
        return userId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public TenantId getTenantId() {
        return tenantId;
    }

    @Override
    public UserId userId() {
        return userId;
    }

    @Override
    public DepartmentId departmentId() {
        return departmentId;
    }

    @Override
    public TenantId tenantId() {
        return tenantId;
    }
}
