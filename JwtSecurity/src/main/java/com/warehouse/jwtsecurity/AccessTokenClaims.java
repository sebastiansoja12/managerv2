package com.warehouse.jwtsecurity;

import com.warehouse.jwtsecurity.identificator.DepartmentId;
import com.warehouse.jwtsecurity.identificator.OperatorId;
import com.warehouse.jwtsecurity.identificator.UserId;
import com.warehouse.jwtsecurity.identificator.Username;

public record AccessTokenClaims(UserId userId, OperatorId operatorId, DepartmentId departmentId, Username username) {
}
