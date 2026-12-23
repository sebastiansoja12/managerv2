package com.warehouse.geocoding.infrastructure.adapter.primary;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.warehouse.geocoding.application.port.primary.GeocodingPort;
import com.warehouse.geocoding.infrastructure.adapter.primary.mapper.GeocodingConfigurationApiMapper;
import com.warehouse.infrastructure.event.TenantGeocodingConfigurationCreateEvent;

@Component
public class TenantGeocodingConfigurationEventListener {

    private final GeocodingPort geocodingPort;

    public TenantGeocodingConfigurationEventListener(final GeocodingPort geocodingPort) {
        this.geocodingPort = geocodingPort;
    }

    @EventListener
    public void handle(final TenantGeocodingConfigurationCreateEvent event) {
        geocodingPort.create(GeocodingConfigurationApiMapper.toCreateCommand(event.configuration()));
    }
}
