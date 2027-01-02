package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;

import java.time.LocalDateTime;

public interface DepartmentWorkloadServicePort {

    long countCreatedForDestination(final DepartmentId departmentId, final LocalDateTime createdFromInclusive,
                                    final LocalDateTime createdToExclusive);

    long countActiveDeliveries(final DepartmentId departmentId);

    void transferActiveDeliveries(final DepartmentId sourceDepartmentId, final DepartmentId targetDepartmentId);
}
