package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record DevicePairingCodeCommand(UserId userId, TenantId tenantId, DepartmentCode departmentCode) {
}
