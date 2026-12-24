package com.warehouse.auditlog.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;

import java.util.Objects;

public record AuditLogActor(TenantId tenantId,
                            DepartmentId departmentId,
                            UserId userId,
                            Username username) {

    public AuditLogActor {
        Objects.requireNonNull(tenantId, "AuditLog tenant ID cannot be null");
    }

    public boolean system() {
        return this.userId == null;
    }
}
