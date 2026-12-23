package com.warehouse.auth.infrastructure.adapter.secondary;

import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;

import java.util.Optional;


public class DepartmentServiceAdapter implements DepartmentServicePort {

    private final DepartmentApiService departmentApiService;

    private final TenantContext operatorContext;

    public DepartmentServiceAdapter(final DepartmentApiService departmentApiService,
                                    final TenantContext operatorContext) {
        this.departmentApiService = departmentApiService;
        this.operatorContext = operatorContext;
    }

    @Override
    public Boolean departmentExists(final DepartmentCode departmentCode) {
        return this.departmentApiService.checkIfDepartmentExists(departmentCode);
    }

    @Override
    public Boolean departmentExists(final DepartmentId departmentId, final TenantId operatorId) {
        return operatorContext.runAs(operatorId, () -> departmentApiService.checkIfDepartmentExists(departmentId));
    }

    @Override
    public DepartmentId getDepartmentId(final DepartmentCode departmentCode) {
        final Long departmentId = this.departmentApiService.getDepartmentByCode(departmentCode).departmentId();
        return new DepartmentId(departmentId);
    }

    @Override
    public DepartmentCode getDepartmentCode(final DepartmentId departmentId) {
        return Optional.ofNullable(departmentId)
                .flatMap(departmentApiService::findDepartmentCode)
                .orElse(null);
    }
}
