package com.warehouse.delivery.infrastructure.adapter.primary;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.DepartmentWorkloadApiService;
import com.warehouse.delivery.application.port.primary.DepartmentWorkloadPort;

public class DepartmentWorkloadApiServiceAdapter implements DepartmentWorkloadApiService {

    private final DepartmentWorkloadPort departmentWorkloadPort;

    public DepartmentWorkloadApiServiceAdapter(final DepartmentWorkloadPort departmentWorkloadPort) {
        this.departmentWorkloadPort = departmentWorkloadPort;
    }

    @Override
    public long countCreatedForDestination(final DepartmentId departmentId, final LocalDateTime createdFromInclusive,
                                           final LocalDateTime createdToExclusive) {
        return this.departmentWorkloadPort.countCreatedForDestination(departmentId, createdFromInclusive,
                createdToExclusive);
    }

    @Override
    public long countActiveDeliveries(final DepartmentId departmentId) {
        return this.departmentWorkloadPort.countActiveDeliveries(departmentId);
    }

    @Override
    public void transferActiveDeliveries(final DepartmentId sourceDepartmentId,
                                         final DepartmentId targetDepartmentId) {
        this.departmentWorkloadPort.transferActiveDeliveries(sourceDepartmentId, targetDepartmentId);
    }
}
