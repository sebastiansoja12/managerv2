package com.warehouse.commonassets.repository;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

import java.util.Optional;

public interface TenantContextProvider {

    Optional<TenantDetails> currentContext();

    default TenantId currentTenantId() {
        return currentContext().map(TenantDetails::tenantId)
                .orElseThrow(() -> new IllegalStateException("Tenant context is required"));
    }

    default UserId currentUserId() {
        return currentContext().map(TenantDetails::userId)
                .orElseThrow(() -> new IllegalStateException("User context is required"));
    }

    default DepartmentId currentDepartmentId() {
        return currentContext().map(TenantDetails::departmentId)
                .orElseThrow(() -> new IllegalStateException("Department context is required"));
    }
}
