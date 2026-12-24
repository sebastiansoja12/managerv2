package com.warehouse.auth.infrastructure.adapter.primary.mapper;

import com.warehouse.auth.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.auth.infrastructure.dto.CreateTenantUserApiRequest;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;

public abstract class TenantUserRequestMapper {

    public static CreateTenantUserCommand toCommand(final TenantId tenantId,
                                                      final CreateTenantUserApiRequest request) {
        return new CreateTenantUserCommand(
                tenantId,
                request.firstName(),
                request.lastName(),
                request.username(),
                request.email(),
                request.role(),
                new DepartmentCode(request.departmentCode()),
                request.language()
        );
    }
}
