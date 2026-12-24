package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.infrastructure.event.TenantGeocodingConfigurationCreateEvent;

@ExtendWith(MockitoExtension.class)
class TenantGeocodingConfigurationEventServiceAdapterTest {

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Test
    void shouldPublishGeocodingConfigurationCreateEvent() {
        final TenantGeocodingConfigurationEventServiceAdapter adapter =
                new TenantGeocodingConfigurationEventServiceAdapter(eventPublisher);
        final Instant timestamp = Instant.now();

        adapter.publishTenantCreated(TenantTestFixtures.tenant().snapshot(), timestamp);

        final ArgumentCaptor<TenantGeocodingConfigurationCreateEvent> eventCaptor =
                ArgumentCaptor.forClass(TenantGeocodingConfigurationCreateEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        final TenantGeocodingConfigurationCreateEvent event = eventCaptor.getValue();
        assertEquals(TenantTestFixtures.TENANT_ID, event.tenantId());
        assertEquals("position-stack-api-key", event.configuration().apiKey());
        assertNull(event.configuration().apiPassword());
        assertEquals(timestamp, event.timestamp());
    }
}
