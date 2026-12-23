package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantUser;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.AddressResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantCourierResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDepartmentResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantUserResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ValueResponse;

public abstract class TenantDirectoryResponseMapper {

    public static TenantUserResponse toResponse(final TenantUser user) {
        return new TenantUserResponse(
                new ValueResponse<>(user.userId().value()),
                user.username(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.role(),
                user.departmentCode() != null ? user.departmentCode().getValue() : null,
                user.deleted());
    }

    public static TenantDepartmentResponse toResponse(final TenantDepartment department) {
        return new TenantDepartmentResponse(
                department.departmentId().value(),
                new ValueResponse<>(department.departmentCode().getValue()),
                new AddressResponse(department.city(), department.street(), department.postalCode(),
                        department.countryCode()),
                department.taxId(),
                department.telephoneNumber(),
                department.openingHours(),
                department.email(),
                department.departmentType(),
                department.status());
    }

    public static TenantCourierResponse toResponse(final TenantCourier courier) {
        return new TenantCourierResponse(
                courier.supplierId() != null ? courier.supplierId().value() : null,
                new ValueResponse<>(courier.supplierCode().value()),
                courier.firstName(),
                courier.lastName(),
                courier.telephoneNumber(),
                courier.departmentCode() != null ? new ValueResponse<>(courier.departmentCode().getValue()) : null,
                courier.status());
    }
}
