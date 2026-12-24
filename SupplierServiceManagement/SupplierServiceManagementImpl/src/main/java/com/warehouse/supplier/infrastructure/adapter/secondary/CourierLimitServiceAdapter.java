package com.warehouse.supplier.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.supplier.application.port.secondary.CourierLimitServicePort;

public class CourierLimitServiceAdapter implements CourierLimitServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public CourierLimitServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public int maxCouriersPerDepartment(final DepartmentId departmentId) {
        final DepartmentConfigurationDto configuration =
                this.tenantConfigurationApiService.getDepartmentConfiguration(departmentId);
        if (configuration == null || configuration.capacityPolicy() == null) {
            return 0;
        }
        return configuration.capacityPolicy().maxCouriersPerDepartment();
    }
}
