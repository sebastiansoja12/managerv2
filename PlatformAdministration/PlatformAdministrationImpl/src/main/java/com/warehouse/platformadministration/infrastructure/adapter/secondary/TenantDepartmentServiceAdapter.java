package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.DepartmentCodeDto;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper.TenantDirectoryServiceMapper;

import java.util.List;

public class TenantDepartmentServiceAdapter implements TenantDepartmentServicePort {

    private final DepartmentApiService departmentApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public TenantDepartmentServiceAdapter(final DepartmentApiService departmentApiService,
                                            final TenantScopeExecutor tenantScopeExecutor) {
        this.departmentApiService = departmentApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public List<TenantDepartment> findAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, () -> departmentApiService.getDepartmentDetails()
                .stream()
                .map(TenantDirectoryServiceMapper::toTenantDepartment)
                .toList());
    }

    @Override
    public DepartmentCode create(final TenantScope tenantScope, final CreateTenantDepartmentCommand command) {
        final DepartmentCodeDto departmentCode = tenantScopeExecutor.execute(tenantScope,
                () -> departmentApiService.createDepartment(
                        TenantDirectoryServiceMapper.toCreateDepartmentApiRequest(command)));
        return new DepartmentCode(departmentCode.value());
    }
}
