package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.api.event.TenantCreatedIntegrationEvent;

@ExtendWith(MockitoExtension.class)
class TenantConfigurationEventServiceAdapterTest {

    @Mock
    private IntegrationEventPublisher integrationEventPublisher;

    @Test
    void shouldPublishTenantCreatedIntegrationEventKeyedByTenant() {
        final TenantConfigurationEventServiceAdapter adapter =
                new TenantConfigurationEventServiceAdapter(integrationEventPublisher);
        final Instant timestamp = Instant.now();

        adapter.publishTenantCreated(TenantTestFixtures.tenant().snapshot(),
                TenantTestFixtures.configuration(), timestamp);

        final ArgumentCaptor<IntegrationEvent> eventCaptor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventPublisher).publish(eventCaptor.capture());
        final TenantCreatedIntegrationEvent event = (TenantCreatedIntegrationEvent) eventCaptor.getValue();
        assertEquals(TenantTestFixtures.TENANT_ID, event.tenantId());
        assertEquals(TenantTestFixtures.configurationDto(), event.configuration());
        assertEquals(timestamp, event.timestamp());
        assertEquals(String.valueOf(TenantTestFixtures.TENANT_ID.getValue()), event.eventKey());
    }
}
