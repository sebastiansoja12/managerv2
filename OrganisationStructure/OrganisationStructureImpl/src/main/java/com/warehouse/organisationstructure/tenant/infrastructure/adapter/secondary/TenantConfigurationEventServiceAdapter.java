package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.organisationstructure.api.event.TenantCreatedIntegrationEvent;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.TenantConfigurationDtoMapper;

public class TenantConfigurationEventServiceAdapter implements TenantConfigurationEventServicePort {

    private final IntegrationEventPublisher integrationEventPublisher;

    public TenantConfigurationEventServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void publishTenantCreated(final TenantSnapshot snapshot, final TenantConfiguration configuration,
                                       final Instant timestamp) {
        this.integrationEventPublisher.publish(new TenantCreatedIntegrationEvent(
                snapshot.tenantId(),
                TenantConfigurationDtoMapper.toDtoConfiguration(configuration),
                timestamp
        ));
    }
}
