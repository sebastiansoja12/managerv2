package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import java.time.Instant;

import org.springframework.context.ApplicationEventPublisher;

import com.warehouse.infrastructure.dto.GeocodingConfigurationCreateDto;
import com.warehouse.infrastructure.event.TenantGeocodingConfigurationCreateEvent;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantGeocodingConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantGeocodingConfiguration;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

public class TenantGeocodingConfigurationEventServiceAdapter
        implements TenantGeocodingConfigurationEventServicePort {

    private final ApplicationEventPublisher eventPublisher;

    public TenantGeocodingConfigurationEventServiceAdapter(final ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void publishTenantCreated(final TenantSnapshot snapshot, final Instant timestamp) {
        final TenantGeocodingConfiguration configuration = snapshot.provisioningDetails().geocodingConfiguration();
        eventPublisher.publishEvent(new TenantGeocodingConfigurationCreateEvent(
                snapshot.tenantId(),
                new GeocodingConfigurationCreateDto(
                        blankToNull(configuration.apiUserName()),
                        blankToNull(configuration.apiPassword()),
                        blankToNull(configuration.apiKey()),
                        blankToNull(configuration.clientNumber()),
                        blankToNull(configuration.accessToken()),
                        blankToNull(configuration.refreshToken()),
                        configuration.enabled(),
                        true,
                        configuration.provider()
                ),
                timestamp
        ));
    }

    private String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
