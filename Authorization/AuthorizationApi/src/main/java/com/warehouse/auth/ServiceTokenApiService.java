package com.warehouse.auth;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;

public interface ServiceTokenApiService {
    String issueReturnRequestToken(final OperatorId operatorId, final DepartmentId departmentId);
}
