package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.api.DepartmentCapacityApiService;
import com.warehouse.shipment.application.port.secondary.DepartmentCapacityServicePort;

import java.util.function.ToLongFunction;

public class DepartmentCapacityServiceAdapter implements DepartmentCapacityServicePort {

    private final DepartmentCapacityApiService departmentCapacityApiService;

    public DepartmentCapacityServiceAdapter(final DepartmentCapacityApiService departmentCapacityApiService) {
        this.departmentCapacityApiService = departmentCapacityApiService;
    }

    @Override
    public DepartmentId allocate(final DepartmentId resolvedDepartmentId,
                                 final ToLongFunction<DepartmentId> departmentLoad) {
        return this.departmentCapacityApiService.allocate(resolvedDepartmentId, departmentLoad);
    }
}
