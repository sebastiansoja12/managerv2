package com.warehouse.geocoding.configuration;

import java.time.Duration;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.commonassets.resilience.CircuitBreakerExecutor;
import com.warehouse.commonassets.security.CredentialCipher;
import com.warehouse.geocoding.api.GeocodingCoordinatesService;
import com.warehouse.geocoding.api.PostalCodeService;
import com.warehouse.geocoding.application.port.primary.GeocodingCoordinatesPort;
import com.warehouse.geocoding.application.port.primary.GeocodingCoordinatesPortImpl;
import com.warehouse.geocoding.application.port.secondary.GeocodingProviderServicePort;
import com.warehouse.geocoding.application.port.primary.GeocodingPort;
import com.warehouse.geocoding.application.port.primary.GeocodingPortImpl;
import com.warehouse.geocoding.application.port.primary.PostalCodePort;
import com.warehouse.geocoding.application.port.primary.PostalCodePortImpl;
import com.warehouse.geocoding.application.port.secondary.GeocodingAddressRepository;
import com.warehouse.geocoding.application.port.secondary.GeocodingRepository;
import com.warehouse.geocoding.application.port.secondary.PostalCodeRepository;
import com.warehouse.geocoding.application.service.PostalCodeFinder;
import com.warehouse.geocoding.application.service.GeocodingService;
import com.warehouse.geocoding.application.service.GeocodingServiceImpl;
import com.warehouse.geocoding.infrastructure.adapter.primary.GeocodingServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.primary.GeocodingCoordinatesServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.primary.PostalCodeServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.CircuitBreakerGeocodingProviderAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeocodingAddressReadRepository;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeocodingAddressRepositoryImpl;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeocodingConfigurationRepositoryImpl;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeolocationGeoapifyClientServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeolocationGeocodifyClientServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeolocationOpenCageClientServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.GeolocationPositionStackClientServiceAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.PostalCodeReadRepository;
import com.warehouse.geocoding.infrastructure.adapter.secondary.PostalCodeRepositoryImpl;
import com.warehouse.geocoding.infrastructure.adapter.secondary.RetryGeocodingProviderAdapter;
import com.warehouse.geocoding.infrastructure.adapter.secondary.entity.GeocodingConfigurationEntity;
import com.warehouse.infrastructure.GeocodingApiService;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

@Configuration
public class GeocodingConfig {

    private static final String POSITION_STACK_CIRCUIT_BREAKER = "geocoding-position-stack";
    private static final String GEOAPIFY_CIRCUIT_BREAKER = "geocoding-geoapify";
    private static final String OPEN_CAGE_CIRCUIT_BREAKER = "geocoding-open-cage";
    private static final String GEOCODIFY_CIRCUIT_BREAKER = "geocoding-geocodify";

    @Bean
    public GeocodingRepository geocodingRepository(
            final OperatorFilteredRepository<GeocodingConfigurationEntity> repository,
            final CredentialCipher credentialCipher) {
        return new GeocodingConfigurationRepositoryImpl(repository, credentialCipher);
    }

    @Bean
    public GeocodingService geocodingService(final GeocodingRepository geocodingRepository) {
        return new GeocodingServiceImpl(geocodingRepository);
    }

    @Bean
    public GeocodingPort geocodingPort(final GeocodingService geocodingService) {
        return new GeocodingPortImpl(geocodingService);
    }

    @Bean
    public GeocodingApiService geocodingApiService(final GeocodingPort geocodingPort) {
        return new GeocodingServiceAdapter(geocodingPort);
    }

    @Bean
    public RestTemplate geocodingRestTemplate(
            @Value("${geocoding.http.connect-timeout:2s}") final Duration connectTimeout,
            @Value("${geocoding.http.read-timeout:5s}") final Duration readTimeout) {
        final SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        return new RestTemplate(requestFactory);
    }

    @Bean
    public CircuitBreakerConfig geocodingCircuitBreakerConfig(
            @Value("${geocoding.circuit-breaker.sliding-window-size:20}") final int slidingWindowSize,
            @Value("${geocoding.circuit-breaker.minimum-number-of-calls:10}") final int minimumNumberOfCalls,
            @Value("${geocoding.circuit-breaker.failure-rate-threshold:50}") final float failureRateThreshold,
            @Value("${geocoding.circuit-breaker.wait-duration-in-open-state:30s}") final Duration waitDurationInOpenState,
            @Value("${geocoding.circuit-breaker.permitted-calls-in-half-open-state:3}") final int permittedCallsInHalfOpenState) {
        return CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(slidingWindowSize)
                .minimumNumberOfCalls(minimumNumberOfCalls)
                .failureRateThreshold(failureRateThreshold)
                .waitDurationInOpenState(waitDurationInOpenState)
                .permittedNumberOfCallsInHalfOpenState(permittedCallsInHalfOpenState)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .recordException(new GeocodingTransientFailurePredicate())
                .build();
    }

    @Bean
    public RetryConfig geocodingRetryConfig(
            @Value("${geocoding.retry.max-attempts:3}") final int maxAttempts,
            @Value("${geocoding.retry.initial-delay:200ms}") final Duration initialDelay,
            @Value("${geocoding.retry.max-delay:2s}") final Duration maxDelay) {
        return RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .intervalFunction(IntervalFunction.ofExponentialRandomBackoff(initialDelay, 2.0, 0.5, maxDelay))
                .retryOnException(new GeocodingTransientFailurePredicate())
                .build();
    }

    @Bean
    public GeocodingProviderServicePort positionStackProviderServicePort(final RestTemplate geocodingRestTemplate,
            final CircuitBreakerRegistry circuitBreakerRegistry,
            final CircuitBreakerConfig geocodingCircuitBreakerConfig,
            final CircuitBreakerExecutor circuitBreakerExecutor,
            final RetryConfig geocodingRetryConfig) {
        final GeolocationPositionStackClientServiceAdapter adapter = new GeolocationPositionStackClientServiceAdapter();
        adapter.setRestTemplate(geocodingRestTemplate);
        circuitBreakerRegistry.circuitBreaker(POSITION_STACK_CIRCUIT_BREAKER, geocodingCircuitBreakerConfig);
        return new RetryGeocodingProviderAdapter(
                new CircuitBreakerGeocodingProviderAdapter(adapter, POSITION_STACK_CIRCUIT_BREAKER, circuitBreakerExecutor),
                Retry.of(POSITION_STACK_CIRCUIT_BREAKER, geocodingRetryConfig));
    }

    @Bean
    public GeocodingProviderServicePort geoapifyProviderServicePort(final RestTemplate geocodingRestTemplate,
            final CircuitBreakerRegistry circuitBreakerRegistry,
            final CircuitBreakerConfig geocodingCircuitBreakerConfig,
            final CircuitBreakerExecutor circuitBreakerExecutor,
            final RetryConfig geocodingRetryConfig) {
        final GeolocationGeoapifyClientServiceAdapter adapter = new GeolocationGeoapifyClientServiceAdapter();
        adapter.setRestTemplate(geocodingRestTemplate);
        circuitBreakerRegistry.circuitBreaker(GEOAPIFY_CIRCUIT_BREAKER, geocodingCircuitBreakerConfig);
        return new RetryGeocodingProviderAdapter(
                new CircuitBreakerGeocodingProviderAdapter(adapter, GEOAPIFY_CIRCUIT_BREAKER, circuitBreakerExecutor),
                Retry.of(GEOAPIFY_CIRCUIT_BREAKER, geocodingRetryConfig));
    }

    @Bean
    public GeocodingProviderServicePort openCageProviderServicePort(final RestTemplate geocodingRestTemplate,
            final CircuitBreakerRegistry circuitBreakerRegistry,
            final CircuitBreakerConfig geocodingCircuitBreakerConfig,
            final CircuitBreakerExecutor circuitBreakerExecutor,
            final RetryConfig geocodingRetryConfig) {
        final GeolocationOpenCageClientServiceAdapter adapter = new GeolocationOpenCageClientServiceAdapter();
        adapter.setRestTemplate(geocodingRestTemplate);
        circuitBreakerRegistry.circuitBreaker(OPEN_CAGE_CIRCUIT_BREAKER, geocodingCircuitBreakerConfig);
        return new RetryGeocodingProviderAdapter(
                new CircuitBreakerGeocodingProviderAdapter(adapter, OPEN_CAGE_CIRCUIT_BREAKER, circuitBreakerExecutor),
                Retry.of(OPEN_CAGE_CIRCUIT_BREAKER, geocodingRetryConfig));
    }

    @Bean
    public GeocodingProviderServicePort geocodifyProviderServicePort(final RestTemplate geocodingRestTemplate,
            final CircuitBreakerRegistry circuitBreakerRegistry,
            final CircuitBreakerConfig geocodingCircuitBreakerConfig,
            final CircuitBreakerExecutor circuitBreakerExecutor,
            final RetryConfig geocodingRetryConfig) {
        final GeolocationGeocodifyClientServiceAdapter adapter = new GeolocationGeocodifyClientServiceAdapter();
        adapter.setRestTemplate(geocodingRestTemplate);
        circuitBreakerRegistry.circuitBreaker(GEOCODIFY_CIRCUIT_BREAKER, geocodingCircuitBreakerConfig);
        return new RetryGeocodingProviderAdapter(
                new CircuitBreakerGeocodingProviderAdapter(adapter, GEOCODIFY_CIRCUIT_BREAKER, circuitBreakerExecutor),
                Retry.of(GEOCODIFY_CIRCUIT_BREAKER, geocodingRetryConfig));
    }

    @Bean
    public GeocodingAddressRepository geocodingAddressRepository(final GeocodingAddressReadRepository repository) {
        return new GeocodingAddressRepositoryImpl(repository);
    }

    @Bean
    public GeocodingCoordinatesPort geocodingCoordinatesPort(final GeocodingPort geocodingPort,
            final Set<GeocodingProviderServicePort> providers,
            final GeocodingAddressRepository geocodingAddressRepository) {
        return new GeocodingCoordinatesPortImpl(geocodingPort, providers, geocodingAddressRepository);
    }

    @Bean
    public GeocodingCoordinatesService geocodingCoordinatesService(final GeocodingCoordinatesPort port) {
        return new GeocodingCoordinatesServiceAdapter(port);
    }

    @Bean
    public PostalCodeRepository postalCodeRepository(final PostalCodeReadRepository repository) {
        return new PostalCodeRepositoryImpl(repository);
    }

    @Bean
    public PostalCodePort postalCodePort(final PostalCodeRepository postalCodeRepository) {
        return new PostalCodePortImpl(new PostalCodeFinder(postalCodeRepository));
    }

    @Bean
    public PostalCodeService postalCodeService(final PostalCodePort postalCodePort) {
        return new PostalCodeServiceAdapter(postalCodePort);
    }
}
