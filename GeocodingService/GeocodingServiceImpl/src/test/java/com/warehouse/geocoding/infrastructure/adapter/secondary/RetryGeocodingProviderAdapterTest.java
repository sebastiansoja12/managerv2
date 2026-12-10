package com.warehouse.geocoding.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.commonassets.resilience.CircuitBreakerExecutor;
import com.warehouse.geocoding.application.port.secondary.GeocodingProviderServicePort;
import com.warehouse.geocoding.configuration.GeocodingTransientFailurePredicate;
import com.warehouse.geocoding.domain.vo.Coordinates;
import com.warehouse.geocoding.infrastructure.adapter.secondary.exception.CoordinatesTechnicalException;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

class RetryGeocodingProviderAdapterTest {

    private static final String NAME = "geocoding-test";
    private static final int MAX_ATTEMPTS = 3;
    private static final int MINIMUM_CALLS = 4;

    private GeocodingProviderServicePort delegate;
    private CircuitBreakerRegistry registry;
    private RetryGeocodingProviderAdapter adapter;

    @BeforeEach
    void setUp() {
        this.delegate = mock(GeocodingProviderServicePort.class);
        this.registry = CircuitBreakerRegistry.ofDefaults();
        this.registry.circuitBreaker(NAME, CircuitBreakerConfig.custom()
                .slidingWindowSize(MINIMUM_CALLS)
                .minimumNumberOfCalls(MINIMUM_CALLS)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMinutes(1))
                .recordException(new GeocodingTransientFailurePredicate())
                .build());
        final Retry retry = Retry.of(NAME, RetryConfig.custom()
                .maxAttempts(MAX_ATTEMPTS)
                .waitDuration(Duration.ofMillis(1))
                .retryOnException(new GeocodingTransientFailurePredicate())
                .build());
        this.adapter = new RetryGeocodingProviderAdapter(
                new CircuitBreakerGeocodingProviderAdapter(this.delegate, NAME,
                        new CircuitBreakerExecutor(this.registry)),
                retry);
    }

    @Test
    void shouldDelegateCanHandle() {
        when(this.delegate.canHandle(GeocodingProvider.GEOAPIFY)).thenReturn(true);

        assertTrue(this.adapter.canHandle(GeocodingProvider.GEOAPIFY));
    }

    @Test
    void shouldReturnCoordinatesAfterTransientFailure() {
        final Coordinates coordinates = Coordinates.builder().lat(50.06).lon(19.94).build();
        when(this.delegate.obtainCoordinates(any(), any()))
                .thenThrow(new ResourceAccessException("timeout"))
                .thenThrow(HttpServerErrorException.create(HttpStatus.BAD_GATEWAY, "bad gateway", null, null, null))
                .thenReturn(coordinates);

        assertEquals(coordinates, this.adapter.obtainCoordinates(null, null));
        verify(this.delegate, times(MAX_ATTEMPTS)).obtainCoordinates(any(), any());
    }

    @Test
    void shouldRetryWhenProviderIsRateLimited() {
        final Coordinates coordinates = Coordinates.builder().lat(52.23).lon(21.01).build();
        when(this.delegate.obtainCoordinates(any(), any()))
                .thenThrow(HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "rate limited", null, null,
                        null))
                .thenReturn(coordinates);

        assertEquals(coordinates, this.adapter.obtainCoordinates(null, null));
        verify(this.delegate, times(2)).obtainCoordinates(any(), any());
    }

    @Test
    void shouldGiveUpAfterMaxAttempts() {
        when(this.delegate.obtainCoordinates(any(), any())).thenThrow(new ResourceAccessException("timeout"));

        assertThrows(ResourceAccessException.class, () -> this.adapter.obtainCoordinates(null, null));
        verify(this.delegate, times(MAX_ATTEMPTS)).obtainCoordinates(any(), any());
    }

    @Test
    void shouldNotRetryWhenAddressIsNotFound() {
        when(this.delegate.obtainCoordinates(any(), any()))
                .thenThrow(new CoordinatesTechnicalException("no coordinates"));

        assertThrows(CoordinatesTechnicalException.class, () -> this.adapter.obtainCoordinates(null, null));
        verify(this.delegate, times(1)).obtainCoordinates(any(), any());
    }

    @Test
    void shouldNotRetryClientErrors() {
        when(this.delegate.obtainCoordinates(any(), any()))
                .thenThrow(HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "unauthorized", null, null, null));

        assertThrows(HttpClientErrorException.class, () -> this.adapter.obtainCoordinates(null, null));
        verify(this.delegate, times(1)).obtainCoordinates(any(), any());
    }

    @Test
    void shouldStopRetryingOnceCircuitOpens() {
        when(this.delegate.obtainCoordinates(any(), any())).thenThrow(new ResourceAccessException("timeout"));

        assertThrows(ResourceAccessException.class, () -> this.adapter.obtainCoordinates(null, null));
        assertThrows(CoordinatesTechnicalException.class, () -> this.adapter.obtainCoordinates(null, null));

        assertEquals(CircuitBreaker.State.OPEN, this.registry.circuitBreaker(NAME).getState());
        verify(this.delegate, times(MINIMUM_CALLS)).obtainCoordinates(any(), any());
    }
}
