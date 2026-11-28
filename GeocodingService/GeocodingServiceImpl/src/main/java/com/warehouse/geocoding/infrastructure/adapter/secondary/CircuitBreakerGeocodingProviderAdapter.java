package com.warehouse.geocoding.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.commonassets.resilience.CircuitBreakerExecutor;
import com.warehouse.geocoding.application.port.secondary.GeocodingProviderServicePort;
import com.warehouse.geocoding.domain.vo.Coordinates;
import com.warehouse.geocoding.domain.vo.GeocodingAddress;
import com.warehouse.geocoding.domain.vo.GeocodingConfig;
import com.warehouse.geocoding.infrastructure.adapter.secondary.exception.CoordinatesTechnicalException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

public class CircuitBreakerGeocodingProviderAdapter implements GeocodingProviderServicePort {

    private final GeocodingProviderServicePort delegate;
    private final String circuitBreakerName;
    private final CircuitBreakerExecutor circuitBreakerExecutor;

    public CircuitBreakerGeocodingProviderAdapter(final GeocodingProviderServicePort delegate,
                                                  final String circuitBreakerName,
                                                  final CircuitBreakerExecutor circuitBreakerExecutor) {
        this.delegate = delegate;
        this.circuitBreakerName = circuitBreakerName;
        this.circuitBreakerExecutor = circuitBreakerExecutor;
    }

    @Override
    public boolean canHandle(final GeocodingProvider geocodingProvider) {
        return this.delegate.canHandle(geocodingProvider);
    }

    @Override
    public Coordinates obtainCoordinates(final GeocodingAddress address, final GeocodingConfig config) {
        try {
            return this.circuitBreakerExecutor.execute(this.circuitBreakerName,
                    () -> this.delegate.obtainCoordinates(address, config));
        } catch (final CallNotPermittedException exception) {
            throw new CoordinatesTechnicalException("Geocoding provider " + this.circuitBreakerName
                    + " is temporarily unavailable", exception);
        }
    }
}
