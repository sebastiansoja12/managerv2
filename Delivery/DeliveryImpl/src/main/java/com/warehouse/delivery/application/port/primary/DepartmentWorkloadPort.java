package com.warehouse.delivery.application.port.primary;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DepartmentId;

public interface DepartmentWorkloadPort {

    long countCreatedForDestination(final DepartmentId departmentId, final LocalDateTime createdFromInclusive,
                                    final LocalDateTime createdToExclusive);

    long countActiveDeliveries(final DepartmentId departmentId);

    void transferActiveDeliveries(final DepartmentId sourceDepartmentId, final DepartmentId targetDepartmentId);
}
