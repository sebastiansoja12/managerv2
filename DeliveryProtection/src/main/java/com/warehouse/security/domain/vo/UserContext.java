package com.warehouse.security.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public record UserContext(UserId userId, OperatorId operatorId, DepartmentId departmentId) {
}
