package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.List;

public interface TenantDepartmentServicePort {

    List<TenantDepartment> findAll(final TenantScope tenantScope);

    DepartmentCode create(final TenantScope tenantScope, final CreateTenantDepartmentCommand command);
}
