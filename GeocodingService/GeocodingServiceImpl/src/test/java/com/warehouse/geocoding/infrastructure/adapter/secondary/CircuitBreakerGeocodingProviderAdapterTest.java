package com.warehouse.geocoding.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.commonassets.resilience.CircuitBreakerExecutor;
import com.warehouse.geocoding.application.port.secondary.GeocodingProviderServicePort;
import com.warehouse.geocoding.configuration.GeocodingCircuitBreakerFailurePredicate;
import com.warehouse.geocoding.domain.vo.Coordinates;
import com.warehouse.geocoding.infrastructure.adapter.secondary.exception.CoordinatesTechnicalException;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

class CircuitBreakerGeocodingProviderAdapterTest {

    private static final String NAME = "geocoding-test";
    private static final int MINIMUM_CALLS = 4;

    private GeocodingProviderServicePort delegate;
    private CircuitBreakerRegistry registry;
    private CircuitBreakerGeocodingProviderAdapter adapter;

    @BeforeEach
    void setUp() {
        this.delegate = mock(GeocodingProviderServicePort.class);
        this.registry = CircuitBreakerRegistry.ofDefaults();
        this.registry.circuitBreaker(NAME, CircuitBreakerConfig.custom()
                .slidingWindowSize(MINIMUM_CALLS)
                .minimumNumberOfCalls(MINIMUM_CALLS)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMinutes(1))
                .recordException(new GeocodingCircuitBreakerFailurePredicate())
                .build());
        this.adapter = new CircuitBreakerGeocodingProviderAdapter(this.delegate, NAME,
                new CircuitBreakerExecutor(this.registry));
    }

    @Test
    void shouldReturnCoordinatesFromDelegate() {
        final Coordinates coordinates = Coordinates.builder().lat(50.06).lon(19.94).build();
        when(this.delegate.obtainCoordinates(any(), any())).thenReturn(coordinates);

        assertEquals(coordinates, this.adapter.obtainCoordinates(null, null));
    }

    @Test
    void shouldDelegateCanHandle() {
        when(this.delegate.canHandle(GeocodingProvider.OPEN_CAGE)).thenReturn(true);

        assertTrue(this.adapter.canHandle(GeocodingProvider.OPEN_CAGE));
    }

    @Test
    void shouldRejectCallsWithoutReachingProviderWhenCircuitIsOpen() {
        when(this.delegate.obtainCoordinates(any(), any())).thenThrow(new ResourceAccessException("timeout"));
        for (int call = 0; call < MINIMUM_CALLS; call++) {
            assertThrows(ResourceAccessException.class, () -> this.adapter.obtainCoordinates(null, null));
        }

        final CoordinatesTechnicalException exception = assertThrows(CoordinatesTechnicalException.class,
                () -> this.adapter.obtainCoordinates(null, null));

        assertEquals(CircuitBreaker.State.OPEN, this.registry.circuitBreaker(NAME).getState());
        assertInstanceOf(CallNotPermittedException.class, exception.getCause());
        verify(this.delegate, times(MINIMUM_CALLS)).obtainCoordinates(any(), any());
    }

    @Test
    void shouldKeepCircuitClosedWhenAddressIsNotFound() {
        when(this.delegate.obtainCoordinates(any(), any()))
                .thenThrow(new CoordinatesTechnicalException("no coordinates"));
        for (int call = 0; call < MINIMUM_CALLS * 2; call++) {
            assertThrows(CoordinatesTechnicalException.class, () -> this.adapter.obtainCoordinates(null, null));
        }

        assertEquals(CircuitBreaker.State.CLOSED, this.registry.circuitBreaker(NAME).getState());
        verify(this.delegate, times(MINIMUM_CALLS * 2)).obtainCoordinates(any(), any());
    }
}
