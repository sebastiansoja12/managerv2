package com.warehouse.returning.configuration;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;

import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.application.port.primary.ReturnPortImpl;
import com.warehouse.returning.application.service.ReturnLookupService;
import com.warehouse.returning.application.service.ReturnProcessingService;
import com.warehouse.returning.application.service.ReturnRegistrationService;
import com.warehouse.returning.domain.port.secondary.ProcessCommunicationServicePort;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.port.secondary.ShipmentNotifyClientPort;
import com.warehouse.returning.domain.service.ReturnPackageIdGenerator;
import com.warehouse.returning.infrastructure.adapter.secondary.ProcessCommunicationServiceAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturnReadRepository;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturnTokenServiceAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturningRepositoryImpl;
import com.warehouse.returning.infrastructure.adapter.secondary.ShipmentNotifyClientAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.ShipmentNotifyClientMockAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.resilience.ResilientCallExecutor;
import com.warehouse.returning.infrastructure.adapter.secondary.resilience.TransientFailure;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

@Configuration
public class ReturningConfiguration {

    @Bean
    public ReturnPort returnPort(final ReturnRepository returnRepository,
                                 final ReturnProcessingService returnProcessingService,
                                 final ReturnTokenServicePort returnTokenServicePort,
                                 final ReturnRegistrationService returnRegistrationService,
                                 final ProcessCommunicationServicePort processCommunicationServicePort,
                                 final ReturnLookupService returnLookupService) {
        return new ReturnPortImpl(returnRepository, new ReturnPackageIdGenerator(), returnProcessingService,
                returnTokenServicePort, returnRegistrationService, processCommunicationServicePort,
                returnLookupService);
    }

    @Bean
    public ReturnLookupService returnLookupService(final ReturnTokenServicePort returnTokenServicePort,
                                                   final ReturnRepository returnRepository) {
        return new ReturnLookupService(returnTokenServicePort, returnRepository);
    }

    @Bean
    public ProcessCommunicationServicePort processCommunicationServicePort(
            final IntegrationEventPublisher integrationEventPublisher,
            final PlatformTransactionManager transactionManager,
            final CurrentUserService currentUserService) {
        final TransactionTemplate requiresNewTransaction = new TransactionTemplate(transactionManager);
        requiresNewTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return new ProcessCommunicationServiceAdapter(integrationEventPublisher, requiresNewTransaction,
                currentUserService, Clock.systemUTC());
    }

    @Bean
    public ReturnTokenServicePort returnTokenServicePort(
            @Value("${deliveryprotection.url}") final String deliveryProtectionUrl,
            final ResilientCallExecutor resilientCallExecutor,
            final CurrentUserService currentUserService) {
        return new ReturnTokenServiceAdapter(RestClient.builder()
                .baseUrl(deliveryProtectionUrl)
                .requestFactory(new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                        .version(HttpClient.Version.HTTP_1_1)
                        .build()))
                .build(), resilientCallExecutor, currentUserService);
    }

    @Bean
    public CurrentUserService currentUserService() {
        return new CurrentUserService();
    }

    @Bean
    public ResilientCallExecutor resilientCallExecutor(
            @Value("${returning.resilience.retry.max-attempts:3}") final int maxAttempts,
            @Value("${returning.resilience.retry.initial-wait:PT0.5S}") final Duration initialWait,
            @Value("${returning.resilience.retry.multiplier:2}") final double multiplier,
            @Value("${returning.resilience.circuit-breaker.failure-rate-threshold:50}") final float failureRateThreshold,
            @Value("${returning.resilience.circuit-breaker.sliding-window-size:20}") final int slidingWindowSize,
            @Value("${returning.resilience.circuit-breaker.minimum-number-of-calls:10}") final int minimumNumberOfCalls,
            @Value("${returning.resilience.circuit-breaker.wait-in-open-state:PT30S}") final Duration waitInOpenState) {
        final TransientFailure transientFailure = new TransientFailure();
        return new ResilientCallExecutor(
                CircuitBreakerRegistry.of(CircuitBreakerConfig.custom()
                        .failureRateThreshold(failureRateThreshold)
                        .slidingWindowSize(slidingWindowSize)
                        .minimumNumberOfCalls(minimumNumberOfCalls)
                        .waitDurationInOpenState(waitInOpenState)
                        .recordException(transientFailure)
                        .build()),
                RetryRegistry.of(RetryConfig.custom()
                        .maxAttempts(maxAttempts)
                        .intervalFunction(IntervalFunction.ofExponentialBackoff(initialWait, multiplier))
                        .retryOnException(transientFailure)
                        .ignoreExceptions(CallNotPermittedException.class)
                        .build()));
    }

    @Bean
    public ReturnRegistrationService returnRegistrationService(final ReturnProcessingService returnProcessingService,
                                                               final ReturnTokenServicePort returnTokenServicePort) {
        return new ReturnRegistrationService(returnProcessingService, returnTokenServicePort);
    }

    @Bean(name = "returning.routeTrackerLogProperties")
    public RouteTrackerLogProperties routeTrackerLogProperties() {
        return new RouteTrackerLogProperties();
    }

    @Bean
	public ReturnRepository returnRepository(ReturnReadRepository repository) {
        return new ReturningRepositoryImpl(repository);
    }

    @Bean
    @ConditionalOnProperty(name = "returning.notify.mock", havingValue = "false")
    public ShipmentNotifyClientPort shipmentNotifyClientPort(final ShipmentProperties shipmentProperties,
                                                             final CurrentUserService currentUserService) {
        return new ShipmentNotifyClientAdapter(shipmentProperties, currentUserService);
    }

    @Bean
    @ConditionalOnProperty(name = "returning.notify.mock", havingValue = "true")
    public ShipmentNotifyClientPort shipmentNotifyClientMockAdapter() {
        return new ShipmentNotifyClientMockAdapter();
    }
}
