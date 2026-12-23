package com.warehouse.commonassets.event.integration.context;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public abstract class TenantAwareContext implements TenantAwareEvent {

    @JsonProperty("userId")
    private UserId userId;
    @JsonProperty("departmentId")
    private DepartmentId departmentId;
    @JsonProperty("tenantId")
    private TenantId tenantId;

    protected TenantAwareContext() {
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
