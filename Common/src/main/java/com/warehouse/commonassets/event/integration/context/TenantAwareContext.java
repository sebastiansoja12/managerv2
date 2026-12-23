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
    @JsonProperty("operatorId")
    private TenantId operatorId;

    protected TenantAwareContext() {
    }

    @Override
    public void assignOperatorContext(final TenantId operatorId,
                                      final UserId userId,
                                      final DepartmentId departmentId) {
        this.userId = userId;
        this.departmentId = departmentId;
        this.operatorId = operatorId;
    }

    @Override
    public void assignOperatorId(final TenantId operatorId) {
        this.operatorId = operatorId;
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
    public TenantId operatorId() {
        return operatorId;
    }
}
