package com.warehouse.organisationstructure.tenantconfiguration.application.service;

import java.util.Optional;
import java.util.function.UnaryOperator;

import com.warehouse.auth.CurrentTenantService;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentConfiguration;

public class CurrentShipmentConfigurationUpdater {

    private final TenantConfigurationService tenantConfigurationService;
    private final CurrentTenantService currentTenantService;

    public CurrentShipmentConfigurationUpdater(final TenantConfigurationService tenantConfigurationService,
                                               final CurrentTenantService currentTenantService) {
        this.tenantConfigurationService = tenantConfigurationService;
        this.currentTenantService = currentTenantService;
    }

    public TenantConfiguration update(final UnaryOperator<ShipmentConfiguration> shipmentConfigurationChange) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        final ShipmentConfiguration currentShipmentConfiguration = Optional
                .ofNullable(currentConfiguration.getShipmentConfiguration())
                .orElseGet(ShipmentConfiguration::defaultConfiguration);
        return tenantConfigurationService.create(tenantId, currentConfiguration.withShipmentConfiguration(
                shipmentConfigurationChange.apply(currentShipmentConfiguration)));
    }
}
