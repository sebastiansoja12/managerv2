package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;

import java.util.function.ToLongFunction;

public interface DepartmentCapacityServicePort {
    DepartmentId allocate(final DepartmentId resolvedDepartmentId, final ToLongFunction<DepartmentId> departmentLoad);
}
