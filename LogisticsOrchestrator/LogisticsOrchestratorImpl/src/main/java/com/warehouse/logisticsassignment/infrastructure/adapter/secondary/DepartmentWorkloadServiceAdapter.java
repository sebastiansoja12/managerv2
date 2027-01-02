package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.DepartmentWorkloadApiService;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentWorkloadServicePort;

import java.time.LocalDateTime;

public class DepartmentWorkloadServiceAdapter implements DepartmentWorkloadServicePort {

    private final DepartmentWorkloadApiService departmentWorkloadApiService;

    public DepartmentWorkloadServiceAdapter(final DepartmentWorkloadApiService departmentWorkloadApiService) {
        this.departmentWorkloadApiService = departmentWorkloadApiService;
    }

    @Override
    public long countCreatedForDestination(final DepartmentId departmentId, final LocalDateTime createdFromInclusive,
                                           final LocalDateTime createdToExclusive) {
        return this.departmentWorkloadApiService.countCreatedForDestination(departmentId, createdFromInclusive,
                createdToExclusive);
    }

    @Override
    public long countActiveDeliveries(final DepartmentId departmentId) {
        return this.departmentWorkloadApiService.countActiveDeliveries(departmentId);
    }

    @Override
    public void transferActiveDeliveries(final DepartmentId sourceDepartmentId,
                                         final DepartmentId targetDepartmentId) {
        this.departmentWorkloadApiService.transferActiveDeliveries(sourceDepartmentId, targetDepartmentId);
    }
}
