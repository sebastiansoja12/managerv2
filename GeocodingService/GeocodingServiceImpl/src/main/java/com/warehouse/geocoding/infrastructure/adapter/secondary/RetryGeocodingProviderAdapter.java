package com.warehouse.geocoding.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.geocoding.application.port.secondary.GeocodingProviderServicePort;
import com.warehouse.geocoding.domain.vo.Coordinates;
import com.warehouse.geocoding.domain.vo.GeocodingAddress;
import com.warehouse.geocoding.domain.vo.GeocodingConfig;

import io.github.resilience4j.retry.Retry;

public class RetryGeocodingProviderAdapter implements GeocodingProviderServicePort {

    private final GeocodingProviderServicePort delegate;
    private final Retry retry;

    public RetryGeocodingProviderAdapter(final GeocodingProviderServicePort delegate, final Retry retry) {
        this.delegate = delegate;
        this.retry = retry;
    }

    @Override
    public boolean canHandle(final GeocodingProvider geocodingProvider) {
        return this.delegate.canHandle(geocodingProvider);
    }

    @Override
    public Coordinates obtainCoordinates(final GeocodingAddress address, final GeocodingConfig config) {
        return this.retry.executeSupplier(() -> this.delegate.obtainCoordinates(address, config));
    }
}
