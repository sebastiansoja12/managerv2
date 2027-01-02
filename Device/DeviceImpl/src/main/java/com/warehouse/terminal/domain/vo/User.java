package com.warehouse.terminal.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;

public record User(UserId userId, DepartmentCode departmentCode, Username username, TenantId tenantId) {
}
