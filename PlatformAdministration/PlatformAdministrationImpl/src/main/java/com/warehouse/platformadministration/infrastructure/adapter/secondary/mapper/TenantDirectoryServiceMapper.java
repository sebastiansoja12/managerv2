package com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper;

import com.warehouse.auth.infrastructure.dto.CreateTenantUserApiRequest;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.department.api.dto.CreateDepartmentApiRequest;
import com.warehouse.organisationstructure.department.api.dto.DepartmentCodeDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDetailsDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentTypeDto;
import com.warehouse.supplier.api.dto.CreateSupplierApiRequest;
import com.warehouse.supplier.api.dto.SupplierCodeDto;
import com.warehouse.supplier.api.dto.SupplierDetailsDto;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantUser;

public abstract class TenantDirectoryServiceMapper {

    public static TenantUser toTenantUser(final UserDto user) {
        return new TenantUser(
                new UserId(user.userId().value()),
                user.username(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.role(),
                user.departmentCode() != null ? new DepartmentCode(user.departmentCode()) : null,
                Boolean.TRUE.equals(user.deleted()));
    }

    public static CreateTenantUserApiRequest toCreateTenantUserApiRequest(final CreateTenantUserCommand command) {
        return new CreateTenantUserApiRequest(
                command.firstName(),
                command.lastName(),
                command.username(),
                command.email(),
                command.role(),
                command.departmentCode().getValue(),
                command.language());
    }

    public static TenantDepartment toTenantDepartment(final DepartmentDetailsDto department) {
        return new TenantDepartment(
                new DepartmentId(department.departmentId().value()),
                new DepartmentCode(department.departmentCode().value()),
                department.city(),
                department.street(),
                department.postalCode(),
                department.countryCode(),
                department.taxId(),
                department.telephoneNumber(),
                department.openingHours(),
                department.email(),
                department.departmentType().name(),
                department.status().name());
    }

    public static CreateDepartmentApiRequest toCreateDepartmentApiRequest(final CreateTenantDepartmentCommand command) {
        return new CreateDepartmentApiRequest(
                new DepartmentCodeDto(command.departmentCode().getValue()),
                command.city(),
                command.street(),
                command.postalCode(),
                command.countryCode(),
                command.taxId(),
                command.telephoneNumber(),
                command.openingHours(),
                command.email(),
                DepartmentTypeDto.valueOf(command.departmentType()));
    }

    public static TenantCourier toTenantCourier(final SupplierDetailsDto supplier) {
        return new TenantCourier(
                supplier.supplierId() != null ? new SupplierId(supplier.supplierId()) : null,
                new SupplierCode(supplier.supplierCode().value()),
                supplier.firstName(),
                supplier.lastName(),
                supplier.telephoneNumber(),
                supplier.departmentCode() != null ? new DepartmentCode(supplier.departmentCode()) : null,
                supplier.status());
    }

    public static CreateSupplierApiRequest toCreateSupplierApiRequest(final CreateTenantCourierCommand command) {
        return new CreateSupplierApiRequest(
                command.supplierCode() != null ? new SupplierCodeDto(command.supplierCode().value()) : null,
                command.firstName(),
                command.lastName(),
                command.telephoneNumber(),
                command.departmentCode().getValue());
    }
}
