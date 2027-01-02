package com.warehouse.terminal.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import com.warehouse.terminal.application.port.secondary.DepartmentServicePort;
import com.warehouse.terminal.domain.model.Department;

public class DepartmentServiceAdapter implements DepartmentServicePort {

    private final DepartmentApiService departmentApiService;

    public DepartmentServiceAdapter(final DepartmentApiService departmentApiService) {
        this.departmentApiService = departmentApiService;
    }

    @Override
    public Department getDepartment(final DepartmentCode departmentCode) {
        if (!Boolean.TRUE.equals(this.departmentApiService.checkIfDepartmentExists(departmentCode))) {
            return null;
        }
        final DepartmentDto department = this.departmentApiService.getDepartmentByCode(departmentCode);
        return new Department(
                department.departmentId() != null ? new DepartmentId(department.departmentId()) : null,
                new DepartmentCode(department.departmentCode()),
                department.coordinates().latitude(),
                department.coordinates().longitude());
    }
}
