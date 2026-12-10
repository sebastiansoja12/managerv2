package com.warehouse.returning.configuration;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.returning.application.port.primary.ClientReturnRequestPort;
import com.warehouse.returning.application.port.primary.ClientReturnRequestPortImpl;
import com.warehouse.returning.application.port.secondary.OperatorReturnsServicePort;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.application.service.ReturnCreationService;
import com.warehouse.returning.application.service.ClientReturnRegistrar;
import com.warehouse.returning.application.service.ReturnRequestCodeIssuer;
import com.warehouse.returning.application.service.ReturnRequestCodeRedeemer;
import com.warehouse.returning.domain.model.ReturnRequestCodeFactory;
import com.warehouse.returning.domain.service.ReturnRequestCodeValueGenerator;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.infrastructure.adapter.primary.ExpiredReturnRequestCodeCleanupJob;
import com.warehouse.returning.infrastructure.adapter.secondary.OperatorReturnsServiceAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturnRequestCodeRepositoryAdapter;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnRequestCodeEntity;

@Configuration
public class ClientReturnRequestConfiguration {

    @Bean
    public ReturnRequestCodePolicy returnRequestCodePolicy(
            @Value("${return-request.code-validity:PT15M}") final Duration codeValidity,
            @Value("${return-request.max-failed-attempts:5}") final int maxFailedAttempts,
            @Value("${return-request.max-issued-codes:3}") final int maxIssuedCodes,
            @Value("${return-request.issue-window:PT30M}") final Duration issueWindow) {
        return new ReturnRequestCodePolicy(codeValidity, maxFailedAttempts, maxIssuedCodes, issueWindow);
    }

    @Bean
    public ReturnRequestCodeFactory returnRequestCodeFactory(final ReturnRequestCodePolicy returnRequestCodePolicy) {
        return new ReturnRequestCodeFactory(Clock.systemUTC(), returnRequestCodePolicy,
                new ReturnRequestCodeValueGenerator());
    }

    @Bean
    public ReturnRequestCodeRepository returnRequestCodeRepository(
            final OperatorFilteredRepository<ReturnRequestCodeEntity> repository,
            final NoOperatorContextRepository<ReturnRequestCodeEntity> allOperatorsRepository) {
        return new ReturnRequestCodeRepositoryAdapter(repository, allOperatorsRepository);
    }

    @Bean
    public OperatorReturnsServicePort operatorReturnsServicePort(
            final OperatorApiService operatorApiService,
            final OperatorConfigurationApiService operatorConfigurationApiService,
            final OperatorContext operatorContext) {
        return new OperatorReturnsServiceAdapter(operatorApiService, operatorConfigurationApiService,
                operatorContext);
    }

    @Bean
    public ReturnRequestCodeIssuer returnRequestCodeIssuer(
            final ReturnRequestCodeRepository returnRequestCodeRepository,
            final ReturnRequestCodeFactory returnRequestCodeFactory,
            final ReturnRequestCodePolicy returnRequestCodePolicy,
            final DomainEventPublisher domainEventPublisher) {
        return new ReturnRequestCodeIssuer(returnRequestCodeRepository, returnRequestCodeFactory,
                returnRequestCodePolicy, domainEventPublisher, Clock.systemUTC());
    }

    @Bean
    public ReturnRequestCodeRedeemer returnRequestCodeRedeemer(
            final ReturnRequestCodeRepository returnRequestCodeRepository,
            final ReturnRequestCodePolicy returnRequestCodePolicy) {
        return new ReturnRequestCodeRedeemer(returnRequestCodeRepository, returnRequestCodePolicy);
    }

    @Bean
    public ClientReturnRegistrar clientReturnRegistrar(final ReturnRequestCodeRedeemer returnRequestCodeRedeemer,
                                                       final ReturnCreationService returnCreationService,
                                                       final ShipmentServicePort shipmentServicePort,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new ClientReturnRegistrar(returnRequestCodeRedeemer, returnCreationService, shipmentServicePort,
                domainEventPublisher, Clock.systemUTC());
    }

    @Bean
    public ClientReturnRequestPort clientReturnRequestPort(
            final ShipmentServicePort shipmentServicePort,
            final OperatorReturnsServicePort operatorReturnsServicePort,
            final ReturnRequestCodeRepository returnRequestCodeRepository,
            final ReturnRequestCodeIssuer returnRequestCodeIssuer,
            final ClientReturnRegistrar clientReturnRegistrar,
            final OperatorContext operatorContext) {
        return new ClientReturnRequestPortImpl(shipmentServicePort, operatorReturnsServicePort,
                returnRequestCodeRepository, returnRequestCodeIssuer, clientReturnRegistrar, operatorContext,
                Clock.systemUTC());
    }

    @Bean
    public ExpiredReturnRequestCodeCleanupJob expiredReturnRequestCodeCleanupJob(
            final ClientReturnRequestPort clientReturnRequestPort,
            final ScheduledJobLock scheduledJobLock) {
        return new ExpiredReturnRequestCodeCleanupJob(clientReturnRequestPort, scheduledJobLock);
    }
}
