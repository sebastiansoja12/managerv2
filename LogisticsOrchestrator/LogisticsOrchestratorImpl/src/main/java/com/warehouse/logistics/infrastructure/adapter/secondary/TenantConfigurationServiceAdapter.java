package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.logistics.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentWorkflowConfigurationDto;

import java.util.Optional;

public class TenantConfigurationServiceAdapter implements TenantConfigurationServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public TenantConfigurationServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public boolean allowsCollectingShipmentsOfAnotherCourier() {
        return Optional.ofNullable(this.tenantConfigurationApiService.getCurrentShipmentConfiguration())
                .map(ShipmentConfigurationDto::workflowConfiguration)
                .filter(ShipmentWorkflowConfigurationDto::allowCollectAnotherCourierShipment)
                .isPresent();
    }
}
