package com.warehouse.security.domain.vo;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record UserContext(UserId userId, OperatorId operatorId, DepartmentId departmentId) {
}
