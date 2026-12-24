package com.warehouse.organisationstructure.tenant.application.service;

import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public class TenantConfigurationResolver {

    private final TenantConfigurationServicePort tenantConfigurationServicePort;

    public TenantConfigurationResolver(final TenantConfigurationServicePort tenantConfigurationServicePort) {
        this.tenantConfigurationServicePort = tenantConfigurationServicePort;
    }

    public TenantConfiguration resolve(final TenantSnapshot snapshot) {
        return tenantConfigurationServicePort.findByTenantId(snapshot.tenantId())
                .orElseGet(() -> defaultFor(snapshot));
    }

    public TenantConfiguration requestedOrDefault(final TenantConfiguration requested,
                                                    final TenantSnapshot snapshot) {
        return requested != null ? requested : defaultFor(snapshot);
    }

    public TenantConfiguration defaultFor(final TenantSnapshot snapshot) {
        return TenantConfiguration.defaultFor(snapshot.supportsInternationalShipping(),
                snapshot.supportsCashOnDelivery(), snapshot.supportsLockers());
    }
}
