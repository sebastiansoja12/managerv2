package com.warehouse.auth;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;

public interface ServiceTokenApiService {
    String issueReturnRequestToken(final TenantId operatorId, final DepartmentId departmentId);
}
