package com.warehouse.supplier.configuration;

import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.department.api.DepartmentLifecycleParticipant;
import com.warehouse.supplier.application.port.secondary.CourierLimitServicePort;
import com.warehouse.supplier.infrastructure.adapter.primary.SupplierDepartmentLifecycleParticipant;
import com.warehouse.supplier.infrastructure.adapter.secondary.CourierLimitServiceAdapter;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.SupplierUserEventPublisher;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierValidityApiService;
import com.warehouse.supplier.infrastructure.adapter.primary.SupplierValidityApiServiceAdapter;
import com.warehouse.supplier.infrastructure.adapter.primary.SupplierApiServiceAdapter;
import com.warehouse.supplier.infrastructure.adapter.primary.SupplierValidityJob;
import com.warehouse.supplier.application.port.primary.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.supplier.application.port.secondary.*;
import com.warehouse.supplier.domain.service.*;
import com.warehouse.supplier.infrastructure.adapter.secondary.*;
import com.warehouse.supplier.infrastructure.adapter.secondary.entity.SupplierEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Configuration
public class SupplierConfiguration {

    @PersistenceContext
    private EntityManager entityManager;

    @Bean
    public SupplyPort supplyPort(final SupplierRepository supplierRepository,
                                 final SupplierCodeGeneratorService supplierCodeGeneratorService,
                                 final DriverLicenseService driverLicenseService,
                                 @Qualifier("supplier.departmentServicePort") final DepartmentServicePort departmentServicePort,
                                 @Qualifier("supplier.userServicePort") final UserServicePort userServicePort,
                                 final CourierLimitServicePort courierLimitServicePort,
                                 @Qualifier("supplier.currentUserServicePort") final CurrentUserServicePort currentUserServicePort,
                                 final DomainEventPublisher domainEventPublisher) {
        return new SupplyPortImpl(supplierRepository, supplierCodeGeneratorService, driverLicenseService,
                departmentServicePort, userServicePort, courierLimitServicePort, currentUserServicePort,
                domainEventPublisher);
    }

    @Bean("supplier.currentUserServicePort")
    public CurrentUserServicePort supplierCurrentUserServicePort(final CurrentUserApiService currentUserApiService) {
        return new CurrentUserServiceAdapter(currentUserApiService);
    }

    @Bean
    public CourierLimitServicePort courierLimitServicePort(
            final TenantConfigurationApiService tenantConfigurationApiService) {
        return new CourierLimitServiceAdapter(tenantConfigurationApiService);
    }

    @Bean
    public DepartmentLifecycleParticipant supplierDepartmentLifecycleParticipant(final SupplyPort supplyPort) {
        return new SupplierDepartmentLifecycleParticipant(supplyPort);
    }

    @Bean("supplier.userServicePort")
    public UserServicePort userServicePort(final SupplierUserEventPublisher supplierUserEventPublisher) {
        return new UserServiceAdapter(supplierUserEventPublisher);
    }

    @Bean
    public SupplierApiService supplierApiService(final SupplyPort supplyPort) {
        return new SupplierApiServiceAdapter(supplyPort);
    }

    @Bean
    public DriverLicenseObserverPort driverLicenseObserverPort(
            final DriverLicenseService driverLicenseService,
            final TenantServicePort tenantServicePort,
            final SupplierRepository supplierRepository,
            final TenantContext tenantContext,
            final MailServicePort mailServicePort) {
        return new DriverLicenseObserverPortImpl(driverLicenseService, tenantServicePort, supplierRepository,
                tenantContext, mailServicePort);
    }

    @Bean
    public SupplierValidityApiService supplierValidityApiService(
            final DriverLicenseObserverPort driverLicenseObserverPort,
            final DangerousGoodObserverPort dangerousGoodObserverPort) {
        return new SupplierValidityApiServiceAdapter(driverLicenseObserverPort, dangerousGoodObserverPort);
    }

    @Bean
    public SupplierValidityJob supplierValidityJob(final DriverLicenseObserverPort driverLicenseObserverPort,
                                                   final DangerousGoodObserverPort dangerousGoodObserverPort,
                                                   final ScheduledJobLock scheduledJobLock) {
        return new SupplierValidityJob(driverLicenseObserverPort, dangerousGoodObserverPort, scheduledJobLock);
    }

    @Bean
    public MailServicePort supplierMailServicePort(final IntegrationEventPublisher integrationEventPublisher) {
        return new MailServiceAdapter(integrationEventPublisher);
    }

    @Bean
    public TenantServicePort supplierTenantServicePort(final TenantApiService tenantApiService) {
        return new TenantServiceAdapter(tenantApiService);
    }

    @Bean
    public DangerousGoodObserverPort dangerousGoodObserverPort(final TenantServicePort tenantServicePort,
                                                               final SupplierRepository supplierRepository,
                                                               final TenantContext tenantContext) {
        return new DangerousGoodObserverPortImpl(tenantServicePort, supplierRepository, tenantContext);
    }

    @Bean
    public DriverLicenseService driverLicenseService() {
        return new DriverLicenseServiceImpl();
    }

    @Bean
    public SupplierCodeGeneratorService generatorService() {
        return new SupplierCodeGeneratorServiceImpl();
    }

    @Bean
    public SupplierRepository supplierRepository(@Qualifier("supplierBaseRepository") final BaseRepository<SupplierEntity> basePathRepository) {
        return new SupplierRepositoryImpl(basePathRepository);
    }

    @Bean
    public BaseRepository<SupplierEntity> supplierBaseRepository(final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean(name = "supplier.departmentServicePort")
    public DepartmentServicePort departmentServicePort(final DepartmentApiService departmentApiService) {
        return new DepartmentServiceAdapter(departmentApiService);
    }
}
