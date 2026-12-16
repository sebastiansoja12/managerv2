package com.warehouse.auth.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentId;

public record CreateSupplierUserCommand(
        String username,
        String firstName,
        String lastName,
        String email,
        DepartmentId departmentId,
        String language) {
}
