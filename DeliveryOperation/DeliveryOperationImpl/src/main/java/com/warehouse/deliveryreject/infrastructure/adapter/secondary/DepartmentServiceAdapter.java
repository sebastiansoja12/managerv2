package com.warehouse.deliveryreject.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.deliveryreject.application.port.secondary.DepartmentServicePort;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;

public class DepartmentServiceAdapter implements DepartmentServicePort {

    private final DepartmentApiService departmentApiService;

    public DepartmentServiceAdapter(final DepartmentApiService departmentApiService) {
        this.departmentApiService = departmentApiService;
    }

    @Override
    public DepartmentId findIdByCode(final DepartmentCode departmentCode) {
        final DepartmentDto department = this.departmentApiService.getDepartmentByCode(departmentCode);
        if (department == null || department.departmentId() == null) {
            throw new IllegalArgumentException("Department not found: " + departmentCode.getValue());
        }
        return new DepartmentId(department.departmentId());
    }
}
