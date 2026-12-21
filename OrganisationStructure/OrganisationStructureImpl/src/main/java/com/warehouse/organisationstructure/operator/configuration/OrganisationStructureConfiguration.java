package com.warehouse.organisationstructure.operator.configuration;

import org.springframework.context.ApplicationEventPublisher;
import java.time.Clock;

import org.springframework.context.annotation.Bean;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import org.springframework.context.annotation.Configuration;

import com.warehouse.organisationstructure.operator.application.service.OperatorCommandValidator;
import com.warehouse.organisationstructure.operator.application.service.OperatorIdAllocator;
import com.warehouse.organisationstructure.operator.application.service.OperatorProvisioningDetailsAssembler;
import com.warehouse.auth.OperatorUserEventPublisher;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.organisationstructure.operator.application.service.OperatorConfigurationResolver;
import com.warehouse.organisationstructure.operator.domain.model.OperatorFactory;
import com.warehouse.organisationstructure.operator.application.port.primary.OperatorPort;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorConfigurationServiceAdapter;
import com.warehouse.organisationstructure.operator.application.port.primary.OperatorPortImpl;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationEventServicePort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorContextServicePort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorDepartmentNotifyPort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorGeocodingConfigurationEventServicePort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorRepository;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorUserNotifyPort;
import com.warehouse.organisationstructure.operator.application.service.OperatorService;
import com.warehouse.organisationstructure.operator.application.service.OperatorServiceImpl;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.primary.OperatorServiceAdapter;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorConfigurationEventServiceAdapter;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorContextServiceAdapter;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorDepartmentNotifyAdapter;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorGeocodingConfigurationEventServiceAdapter;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorReadRepository;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorRepositoryImpl;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorUserNotifyAdapter;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.OperatorConfigurationService;

@Configuration
public class OrganisationStructureConfiguration {

    @Bean
    public OperatorRepository operatorRepository(final OperatorReadRepository operatorReadRepository) {
        return new OperatorRepositoryImpl(operatorReadRepository);
    }

    @Bean
    public OperatorService operatorService(final OperatorRepository operatorRepository,
                                           final OperatorConfigurationServicePort operatorConfigurationServicePort,
                                           final OperatorConfigurationResolver operatorConfigurationResolver,
                                           final DomainEventPublisher domainEventPublisher) {
        return new OperatorServiceImpl(operatorRepository, operatorConfigurationServicePort,
                operatorConfigurationResolver, domainEventPublisher, Clock.systemUTC());
    }

    @Bean("organisationstructure.operatorConfigurationServicePort")
    public OperatorConfigurationServicePort operatorConfigurationServicePort(
            final OperatorConfigurationService operatorConfigurationService) {
        return new OperatorConfigurationServiceAdapter(operatorConfigurationService);
    }

    @Bean
    public OperatorConfigurationResolver operatorConfigurationResolver(
            final OperatorConfigurationServicePort operatorConfigurationServicePort) {
        return new OperatorConfigurationResolver(operatorConfigurationServicePort);
    }

    @Bean
    public OperatorFactory operatorFactory() {
        return new OperatorFactory(Clock.systemUTC());
    }

    @Bean
    public OperatorDepartmentNotifyPort operatorDepartmentNotifyPort(
            final ApplicationEventPublisher applicationEventPublisher) {
        return new OperatorDepartmentNotifyAdapter(applicationEventPublisher);
    }

    @Bean
    public OperatorGeocodingConfigurationEventServicePort operatorGeocodingConfigurationEventServicePort(
            final ApplicationEventPublisher applicationEventPublisher) {
        return new OperatorGeocodingConfigurationEventServiceAdapter(applicationEventPublisher);
    }

    @Bean
    public OperatorConfigurationEventServicePort operatorConfigurationEventServicePort(
            final IntegrationEventPublisher integrationEventPublisher) {
        return new OperatorConfigurationEventServiceAdapter(integrationEventPublisher);
    }

    @Bean
    public OperatorContextServicePort operatorContextServicePort(final OperatorContext operatorContext) {
        return new OperatorContextServiceAdapter(operatorContext);
    }

    @Bean
    public OperatorUserNotifyPort operatorUserNotifyPort(final OperatorUserEventPublisher operatorUserEventPublisher) {
        return new OperatorUserNotifyAdapter(operatorUserEventPublisher);
    }

    @Bean
    public OperatorPort operatorPort(final OperatorService operatorService,
                                     final OperatorFactory operatorFactory,
                                     final OperatorRepository operatorRepository) {
        return new OperatorPortImpl(operatorService, operatorFactory, new OperatorCommandValidator(),
                new OperatorProvisioningDetailsAssembler(), new OperatorIdAllocator(operatorRepository));
    }

    @Bean
    public OperatorApiService operatorApiService(final OperatorPort operatorPort) {
        return new OperatorServiceAdapter(operatorPort);
    }
}
