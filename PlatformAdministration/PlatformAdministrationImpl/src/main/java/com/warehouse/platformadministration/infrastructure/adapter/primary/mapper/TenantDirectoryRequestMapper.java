package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.CreateTenantCourierRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.CreateTenantDepartmentRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.CreateTenantUserRequest;

public abstract class TenantDirectoryRequestMapper {

    public static CreateTenantUserCommand toCommand(final CreateTenantUserRequest request) {
        return new CreateTenantUserCommand(
                request.firstName(),
                request.lastName(),
                request.username(),
                request.email(),
                request.role(),
                new DepartmentCode(request.departmentCode()),
                request.language());
    }

    public static CreateTenantDepartmentCommand toCommand(final CreateTenantDepartmentRequest request) {
        return new CreateTenantDepartmentCommand(
                new DepartmentCode(request.departmentCode()),
                request.city(),
                request.street(),
                request.postalCode(),
                request.countryCode(),
                request.taxId(),
                request.telephoneNumber(),
                request.openingHours(),
                request.email(),
                request.departmentType());
    }

    public static CreateTenantCourierCommand toCommand(final CreateTenantCourierRequest request) {
        return new CreateTenantCourierCommand(
                request.supplierCode() == null || request.supplierCode().isBlank()
                        ? null
                        : new SupplierCode(request.supplierCode()),
                request.firstName(),
                request.lastName(),
                request.telephoneNumber(),
                new DepartmentCode(request.departmentCode()));
    }
}
