package com.warehouse.organisationstructure.department.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.api.DepartmentCapacityApiService;
import com.warehouse.organisationstructure.department.application.port.primary.DepartmentPort;

import java.util.function.ToLongFunction;

public class DepartmentCapacityApiServiceAdapter implements DepartmentCapacityApiService {

    private final DepartmentPort departmentPort;

    public DepartmentCapacityApiServiceAdapter(final DepartmentPort departmentPort) {
        this.departmentPort = departmentPort;
    }

    @Override
    public DepartmentId allocate(final DepartmentId resolvedDepartmentId,
                                 final ToLongFunction<DepartmentId> departmentLoad) {
        return this.departmentPort.allocateCapacity(resolvedDepartmentId, departmentLoad);
    }
}
