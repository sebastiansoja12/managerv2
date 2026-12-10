package com.warehouse.returning.configuration;

import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnDetailsMapper;
import org.springframework.transaction.support.TransactionTemplate;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.returning.application.port.secondary.ReturnConsumedEventServicePort;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturnConsumedEventServiceAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnConsumedEventEntity;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnProcessingStateEntity;
import java.time.Clock;
import com.warehouse.returning.application.port.primary.ReturnProcessingPort;
import com.warehouse.returning.application.port.primary.ReturnProcessingPortImpl;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.ServiceTokenApiService;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.application.port.primary.ReturnPortImpl;
import com.warehouse.returning.application.port.secondary.ReturningTrackManagerServicePort;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.infrastructure.adapter.primary.mapper.ReturnPackageRequestMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturningTrackManagerAuthorization;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturningTrackManagerServiceClientAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.ShipmentServiceAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnPackageOutboundMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnPackageResponseMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ShipmentServiceMapper;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.returning.application.port.secondary.CurrentUserServicePort;
import com.warehouse.returning.application.port.secondary.DepartmentServicePort;
import com.warehouse.returning.application.port.secondary.UserServicePort;
import com.warehouse.returning.application.service.ReturnCreationService;
import com.warehouse.returning.application.service.ReturnDepartmentAccessService;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.tools.returning.ReturnProperties;
import com.warehouse.commonassets.resilience.ResiliencePolicy;
import com.warehouse.commonassets.resilience.ResilientCallExecutor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ReturningConfiguration implements WebMvcConfigurer {

    @Bean
    public ReturnProcessingPort returnProcessingPort(
            final ShipmentServicePort shipmentServicePort,
            final ReturnConsumedEventServicePort consumedEventServicePort,
            final OperatorContext operatorContext,
            final TransactionTemplate transactionTemplate) {
        return new ReturnProcessingPortImpl(
                shipmentServicePort, consumedEventServicePort, operatorContext, transactionTemplate);
    }

    @Override
    public void addFormatters(final FormatterRegistry registry) {
        registry.addConverter(String.class, DepartmentId.class, source -> new DepartmentId(Long.valueOf(source)));
        registry.addConverter(String.class, ShipmentId.class, source -> new ShipmentId(Long.valueOf(source)));
        registry.addConverter(String.class, ReturnPackageId.class, source -> new ReturnPackageId(Long.valueOf(source)));
    }

    @Bean
    public ReturnDepartmentAccessService returnDepartmentAccessService(
            final CurrentUserServicePort currentUserServicePort) {
        return new ReturnDepartmentAccessService(currentUserServicePort);
    }

    @Bean
    public ReturnPort returnPort(final ReturningTrackManagerServicePort returningTrackManagerServicePort,
                                 final ShipmentServicePort shipmentServicePort,
                                 final DepartmentServicePort departmentServicePort,
                                 final ReturnCreationService returnCreationService,
                                 final ReturnDepartmentAccessService returnDepartmentAccessService,
                                 final UserServicePort userServicePort) {
        return new ReturnPortImpl(returningTrackManagerServicePort, shipmentServicePort, departmentServicePort,
                returnCreationService, returnDepartmentAccessService, userServicePort);
    }

    @Bean
    public ReturnCreationService returnCreationService(final ShipmentServicePort shipmentServicePort,
                                                       final ReturningTrackManagerServicePort returningTrackManagerServicePort,
                                                       final TransactionTemplate transactionTemplate) {
        return new ReturnCreationService(shipmentServicePort, returningTrackManagerServicePort, transactionTemplate);
    }

    @Bean
    public ShipmentServicePort shipmentServicePort(final ShipmentApiService shipmentApiService,
                                                   final ShipmentServiceMapper shipmentServiceMapper) {
        return new ShipmentServiceAdapter(shipmentApiService, shipmentServiceMapper);
    }

    @Bean
    public ShipmentServiceMapper shipmentServiceMapper() {
        return new ShipmentServiceMapper();
    }

    @Bean
    public ReturnPackageRequestMapper returnPackageRequestMapper() {
        return new ReturnPackageRequestMapper();
    }

    @Bean
    public ReturnPackageOutboundMapper returnPackageOutboundMapper() {
        return new ReturnPackageOutboundMapper();
    }

    @Bean
    public ReturnPackageResponseMapper returnPackageResponseMapper() {
        return new ReturnPackageResponseMapper();
    }

    @Bean
    public ReturningTrackManagerServicePort returningTrackManagerServicePort(
            final RestClient.Builder restClientBuilder,
            final ReturnProperties returnProperties,
            final CurrentUserApiService currentUserApiService,
            final ServiceTokenApiService serviceTokenApiService,
            final ReturnPackageOutboundMapper returnPackageOutboundMapper,
            final ReturnPackageResponseMapper returnPackageResponseMapper,
            final DepartmentServicePort departmentServicePort,
            final ShipmentServicePort shipmentServicePort,
            final UserServicePort userServicePort,
            @Qualifier("returningResilientCallExecutor") final ResilientCallExecutor resilientCallExecutor) {
        return new ReturningTrackManagerServiceClientAdapter(
                restClientBuilder,
                returnProperties,
                new ReturningTrackManagerAuthorization(currentUserApiService, serviceTokenApiService),
                returnPackageOutboundMapper,
                returnPackageResponseMapper,
                new ReturnDetailsMapper(departmentServicePort, shipmentServicePort, userServicePort),
                resilientCallExecutor
        );
    }

    @Bean("returningResilientCallExecutor")
    public ResilientCallExecutor returningResilientCallExecutor(
            @Value("${return.resilience.retry.max-attempts:3}") final int maxAttempts,
            @Value("${return.resilience.retry.initial-wait:PT0.5S}") final Duration initialWait,
            @Value("${return.resilience.retry.multiplier:2}") final double multiplier,
            @Value("${return.resilience.circuit-breaker.failure-rate-threshold:50}") final float failureRateThreshold,
            @Value("${return.resilience.circuit-breaker.sliding-window-size:20}") final int slidingWindowSize,
            @Value("${return.resilience.circuit-breaker.minimum-number-of-calls:10}") final int minimumNumberOfCalls,
            @Value("${return.resilience.circuit-breaker.wait-in-open-state:PT30S}") final Duration waitInOpenState) {
        return ResilientCallExecutor.of("returning-track-manager", new ResiliencePolicy(maxAttempts, initialWait, multiplier,
                failureRateThreshold, slidingWindowSize, minimumNumberOfCalls, waitInOpenState));
    }

    @Bean
    public ReturnConsumedEventServicePort returnConsumedEventServicePort(
            final OperatorFilteredRepository<ReturnProcessingStateEntity> processingStateRepository,
            final OperatorFilteredRepository<ReturnConsumedEventEntity> consumedEventRepository) {
        return new ReturnConsumedEventServiceAdapter(processingStateRepository, consumedEventRepository, Clock.systemUTC());
    }
}
