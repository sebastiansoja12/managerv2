package com.warehouse.auth.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;

public record CreateOperatorUserCommand(
        TenantId operatorId,
        String firstName,
        String lastName,
        String username,
        String email,
        String role,
        DepartmentCode departmentCode,
        String language) {
}
