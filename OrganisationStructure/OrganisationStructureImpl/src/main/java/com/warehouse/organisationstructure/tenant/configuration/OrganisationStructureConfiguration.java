package com.warehouse.organisationstructure.tenant.configuration;

import org.springframework.context.ApplicationEventPublisher;
import java.time.Clock;

import org.springframework.context.annotation.Bean;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import org.springframework.context.annotation.Configuration;

import com.warehouse.organisationstructure.tenant.application.service.TenantCommandValidator;
import com.warehouse.organisationstructure.tenant.application.service.TenantIdAllocator;
import com.warehouse.organisationstructure.tenant.application.service.TenantProvisioningDetailsAssembler;
import com.warehouse.auth.TenantUserEventPublisher;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenant.application.service.TenantConfigurationResolver;
import com.warehouse.organisationstructure.tenant.domain.model.TenantFactory;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantConfigurationServiceAdapter;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPortImpl;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantContextServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantDepartmentNotifyPort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantGeocodingConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantUserNotifyPort;
import com.warehouse.organisationstructure.tenant.application.service.TenantService;
import com.warehouse.organisationstructure.tenant.application.service.TenantServiceImpl;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.TenantServiceAdapter;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantConfigurationEventServiceAdapter;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantContextServiceAdapter;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantDepartmentNotifyAdapter;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantGeocodingConfigurationEventServiceAdapter;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantReadRepository;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantRepositoryImpl;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantUserNotifyAdapter;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;

@Configuration
public class OrganisationStructureConfiguration {

    @Bean
    public TenantRepository tenantRepository(final TenantReadRepository tenantReadRepository) {
        return new TenantRepositoryImpl(tenantReadRepository);
    }

    @Bean
    public TenantService tenantService(final TenantRepository tenantRepository,
                                           final TenantConfigurationServicePort tenantConfigurationServicePort,
                                           final TenantConfigurationResolver tenantConfigurationResolver,
                                           final DomainEventPublisher domainEventPublisher) {
        return new TenantServiceImpl(tenantRepository, tenantConfigurationServicePort,
                tenantConfigurationResolver, domainEventPublisher, Clock.systemUTC());
    }

    @Bean("organisationstructure.tenantConfigurationServicePort")
    public TenantConfigurationServicePort tenantConfigurationServicePort(
            final TenantConfigurationService tenantConfigurationService) {
        return new TenantConfigurationServiceAdapter(tenantConfigurationService);
    }

    @Bean
    public TenantConfigurationResolver tenantConfigurationResolver(
            final TenantConfigurationServicePort tenantConfigurationServicePort) {
        return new TenantConfigurationResolver(tenantConfigurationServicePort);
    }

    @Bean
    public TenantFactory tenantFactory() {
        return new TenantFactory(Clock.systemUTC());
    }

    @Bean
    public TenantDepartmentNotifyPort tenantDepartmentNotifyPort(
            final ApplicationEventPublisher applicationEventPublisher) {
        return new TenantDepartmentNotifyAdapter(applicationEventPublisher);
    }

    @Bean
    public TenantGeocodingConfigurationEventServicePort tenantGeocodingConfigurationEventServicePort(
            final ApplicationEventPublisher applicationEventPublisher) {
        return new TenantGeocodingConfigurationEventServiceAdapter(applicationEventPublisher);
    }

    @Bean
    public TenantConfigurationEventServicePort tenantConfigurationEventServicePort(
            final IntegrationEventPublisher integrationEventPublisher) {
        return new TenantConfigurationEventServiceAdapter(integrationEventPublisher);
    }

    @Bean
    public TenantContextServicePort tenantContextServicePort(final TenantContext tenantContext) {
        return new TenantContextServiceAdapter(tenantContext);
    }

    @Bean
    public TenantUserNotifyPort tenantUserNotifyPort(final TenantUserEventPublisher tenantUserEventPublisher) {
        return new TenantUserNotifyAdapter(tenantUserEventPublisher);
    }

    @Bean
    public TenantPort tenantPort(final TenantService tenantService,
                                     final TenantFactory tenantFactory,
                                     final TenantRepository tenantRepository) {
        return new TenantPortImpl(tenantService, tenantFactory, new TenantCommandValidator(),
                new TenantProvisioningDetailsAssembler(), new TenantIdAllocator(tenantRepository));
    }

    @Bean
    public TenantApiService tenantApiService(final TenantPort tenantPort) {
        return new TenantServiceAdapter(tenantPort);
    }
}
