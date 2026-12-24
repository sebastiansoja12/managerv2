package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.organisationstructure.api.event.TenantCreatedIntegrationEvent;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.TenantConfigurationEventMapper;

@Component
public class TenantConfigurationKafkaEventListener {

    private final TenantConfigurationPort tenantConfigurationPort;

    public TenantConfigurationKafkaEventListener(final TenantConfigurationPort tenantConfigurationPort) {
        this.tenantConfigurationPort = tenantConfigurationPort;
    }

    @IntegrationEventListener(group = "manager-tenant-configuration-create")
    public void handle(final TenantCreatedIntegrationEvent event) {
        final TenantConfiguration configuration = TenantConfigurationEventMapper.toModel(event.configuration());
        tenantConfigurationPort.create(event.tenantId(), configuration);
    }
}
