package com.warehouse.auth.application.port.primary.command;

import com.warehouse.commonassets.identificator.DepartmentCode;

public record CreateUserCommand(
        String firstName,
        String lastName,
        String username,
        String email,
        String role,
        DepartmentCode departmentCode,
        String language) {
}
