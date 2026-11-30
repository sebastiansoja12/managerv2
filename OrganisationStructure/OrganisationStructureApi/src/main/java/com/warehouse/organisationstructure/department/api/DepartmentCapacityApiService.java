package com.warehouse.organisationstructure.department.api;

import com.warehouse.commonassets.identificator.DepartmentId;

import java.util.function.ToLongFunction;

public interface DepartmentCapacityApiService {
    DepartmentId allocate(final DepartmentId resolvedDepartmentId, final ToLongFunction<DepartmentId> departmentLoad);
}
