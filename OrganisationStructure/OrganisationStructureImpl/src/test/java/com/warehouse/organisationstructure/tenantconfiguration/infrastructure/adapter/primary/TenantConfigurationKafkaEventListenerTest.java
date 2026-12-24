package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary;

import com.warehouse.commonassets.enumeration.Feature;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.api.event.TenantCreatedIntegrationEvent;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;

@ExtendWith(MockitoExtension.class)
class TenantConfigurationKafkaEventListenerTest {

    @Mock
    private TenantConfigurationPort tenantConfigurationPort;

    @Test
    void shouldCreateConfigurationFromTenantCreatedEvent() {
        final TenantConfigurationKafkaEventListener listener =
                new TenantConfigurationKafkaEventListener(tenantConfigurationPort);
        final TenantCreatedIntegrationEvent event = new TenantCreatedIntegrationEvent(
                TenantTestFixtures.TENANT_ID,
                TenantTestFixtures.configurationDto(),
                Instant.now()
        );

        listener.handle(event);

        final ArgumentCaptor<TenantConfiguration> configurationCaptor =
                ArgumentCaptor.forClass(TenantConfiguration.class);
        verify(tenantConfigurationPort).create(
                eq(TenantTestFixtures.TENANT_ID),
                configurationCaptor.capture()
        );
        final TenantConfiguration configuration = configurationCaptor.getValue();
        assertEquals(31.5, configuration.getShipmentLimits().getMaxWeight());
        assertEquals(4, configuration.getDeliveryTimeConfiguration().getMaxDeliveryDays());
        assertTrue(configuration.isEnabled(Feature.INTERNATIONAL_SHIPPING));
    }
}
