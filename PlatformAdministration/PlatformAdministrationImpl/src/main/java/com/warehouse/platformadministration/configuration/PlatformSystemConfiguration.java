package com.warehouse.platformadministration.configuration;

import tools.jackson.databind.ObjectMapper;
import com.warehouse.asyncjob.api.ReadModelRebuildApiService;
import com.warehouse.auth.TenantSessionApiService;
import com.warehouse.logisticsassignment.api.DepartmentAssignmentApiService;
import com.warehouse.platformadministration.application.port.primary.TenantAdminActionPort;
import com.warehouse.platformadministration.application.port.primary.TenantAdminActionPortImpl;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.platformadministration.application.port.secondary.DepartmentAssignmentRunServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.application.service.TenantJobRegistry;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.CourierAssignmentOrchestrationJobServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.CourierAssignmentRecoveryJobServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.CourierAssignmentRunCleanupJobServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.DepartmentAssignmentRunServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.DangerousGoodValidationJobServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.DriverLicenseValidationJobServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.InactiveDepartmentArchiveJobServiceAdapter;
import com.warehouse.supplier.api.SupplierValidityApiService;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.platformadministration.application.port.primary.MaintenanceModePort;
import com.warehouse.platformadministration.application.port.primary.MaintenanceModePortImpl;
import com.warehouse.platformadministration.application.port.primary.TenantAccessPort;
import com.warehouse.platformadministration.application.port.primary.TenantAccessPortImpl;
import com.warehouse.platformadministration.application.port.primary.TenantSettingsPort;
import com.warehouse.platformadministration.application.port.primary.TenantSettingsPortImpl;
import com.warehouse.platformadministration.application.port.primary.ReadModelRebuildPort;
import com.warehouse.platformadministration.application.port.primary.ReadModelRebuildPortImpl;
import com.warehouse.platformadministration.application.port.primary.SystemStatusPort;
import com.warehouse.platformadministration.application.port.primary.SystemStatusPortImpl;
import com.warehouse.platformadministration.application.port.secondary.DatabaseStatusServicePort;
import com.warehouse.platformadministration.application.port.secondary.MaintenanceModeRepository;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.application.port.secondary.ReadModelRebuildServicePort;
import com.warehouse.platformadministration.application.port.secondary.RuntimeStatusServicePort;
import com.warehouse.platformadministration.infrastructure.adapter.primary.MaintenanceModeInterceptor;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.DatabaseStatusServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.MaintenanceModeRepositoryImpl;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantScopeExecutor;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantSessionServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantShipmentSettingsServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.PlatformMaintenanceReadRepository;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.ReadModelRebuildServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.RuntimeStatusServiceAdapter;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.eventoutbox.system.SystemVariableDefinition;
import com.warehouse.platformadministration.application.port.primary.SystemVariablePort;
import com.warehouse.platformadministration.application.port.primary.SystemVariablePortImpl;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableRepository;
import com.warehouse.platformadministration.domain.model.SystemVariableCatalog;
import com.warehouse.platformadministration.infrastructure.adapter.primary.SystemVariableStartupPublisher;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.PlatformSystemVariableReadRepository;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.SystemVariableEventServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.SystemVariableRepositoryImpl;
import com.warehouse.platformadministration.application.port.primary.IntegrationDeadLetterPort;
import com.warehouse.platformadministration.application.port.primary.IntegrationDeadLetterPortImpl;
import com.warehouse.platformadministration.domain.service.IntegrationDeadLetterFactory;
import com.warehouse.platformadministration.application.service.PlatformOwnerGuard;
import com.warehouse.platformadministration.infrastructure.adapter.primary.IntegrationDeadLetterListener;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.DeadLetterRecordMapper;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.IntegrationDeadLetterReadRepository;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.IntegrationDeadLetterReplayServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.IntegrationDeadLetterRepositoryImpl;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper.IntegrationDeadLetterEntityMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.time.Clock;

@Configuration
public class PlatformSystemConfiguration {

    @Bean("platformAdministration.tenantSessionServicePort")
    public TenantSessionServicePort tenantSessionServicePort(final TenantSessionApiService tenantSessionApiService) {
        return new TenantSessionServiceAdapter(tenantSessionApiService);
    }

    @Bean
    public TenantAccessPort tenantAccessPort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final TenantSessionServicePort tenantSessionServicePort) {
        return new TenantAccessPortImpl(tenantServicePort, tenantSessionServicePort);
    }

    @Bean
    public MaintenanceModeRepository maintenanceModeRepository(final PlatformMaintenanceReadRepository repository) {
        return new MaintenanceModeRepositoryImpl(repository, Clock.systemUTC());
    }

    @Bean
    public MaintenanceModePort maintenanceModePort(final MaintenanceModeRepository maintenanceModeRepository,
                                                   final PlatformActorServicePort platformActorServicePort) {
        return new MaintenanceModePortImpl(maintenanceModeRepository, platformActorServicePort, Clock.systemUTC());
    }

    @Bean
    public SystemVariableCatalog systemVariableCatalog(final List<SystemVariableDefinition<?>> definitions) {
        return new SystemVariableCatalog(definitions);
    }

    @Bean
    public SystemVariableRepository systemVariableRepository(final PlatformSystemVariableReadRepository repository) {
        return new SystemVariableRepositoryImpl(repository);
    }

    @Bean
    public SystemVariablePort systemVariablePort(final SystemVariableCatalog systemVariableCatalog,
                                                 final SystemVariableRepository systemVariableRepository,
                                                 final IntegrationEventPublisher integrationEventPublisher,
                                                 final PlatformActorServicePort platformActorServicePort,
                                                 final PlatformTransactionManager transactionManager) {
        return new SystemVariablePortImpl(systemVariableCatalog, systemVariableRepository,
                new SystemVariableEventServiceAdapter(integrationEventPublisher), new PlatformOwnerGuard(platformActorServicePort),
                new TransactionTemplate(transactionManager), Clock.systemUTC());
    }

    @Bean
    public SystemVariableStartupPublisher systemVariableStartupPublisher(final SystemVariablePort systemVariablePort) {
        return new SystemVariableStartupPublisher(systemVariablePort);
    }

    @Bean
    public IntegrationDeadLetterPort integrationDeadLetterPort(final IntegrationDeadLetterReadRepository repository,
                                                               final KafkaTemplate<String, String> kafkaTemplate,
                                                               final PlatformActorServicePort platformActorServicePort,
                                                               final PlatformTransactionManager transactionManager,
                                                               final ObjectMapper objectMapper) {
        return new IntegrationDeadLetterPortImpl(
                new IntegrationDeadLetterRepositoryImpl(repository, new IntegrationDeadLetterEntityMapper(objectMapper)),
                new IntegrationDeadLetterReplayServiceAdapter(kafkaTemplate), new IntegrationDeadLetterFactory(),
                new PlatformOwnerGuard(platformActorServicePort), new TransactionTemplate(transactionManager),
                Clock.systemUTC());
    }

    @Bean
    @ConditionalOnProperty(name = "manager.events.dead-letters.collector.enabled", havingValue = "true",
            matchIfMissing = true)
    public IntegrationDeadLetterListener integrationDeadLetterListener(
            final IntegrationDeadLetterPort integrationDeadLetterPort) {
        return new IntegrationDeadLetterListener(integrationDeadLetterPort, new DeadLetterRecordMapper());
    }

    @Bean
    public RuntimeStatusServicePort runtimeStatusServicePort(final Environment environment,
                                                             final ObjectProvider<BuildProperties> buildProperties) {
        return new RuntimeStatusServiceAdapter(environment, buildProperties, Clock.systemUTC());
    }

    @Bean
    public DatabaseStatusServicePort databaseStatusServicePort(final DataSource dataSource,
                                                               final JdbcTemplate jdbcTemplate) {
        return new DatabaseStatusServiceAdapter(dataSource, jdbcTemplate);
    }

    @Bean
    public SystemStatusPort systemStatusPort(final RuntimeStatusServicePort runtimeStatusServicePort,
                                             final DatabaseStatusServicePort databaseStatusServicePort,
                                             final MaintenanceModeRepository maintenanceModeRepository) {
        return new SystemStatusPortImpl(runtimeStatusServicePort, databaseStatusServicePort, maintenanceModeRepository);
    }

    @Bean
    public ReadModelRebuildServicePort readModelRebuildServicePort(
            final ReadModelRebuildApiService readModelRebuildApiService) {
        return new ReadModelRebuildServiceAdapter(readModelRebuildApiService);
    }

    @Bean
    public TenantJobServicePort courierAssignmentOrchestrationJobServicePort(
            final DepartmentAssignmentApiService departmentAssignmentApiService) {
        return new CourierAssignmentOrchestrationJobServiceAdapter(departmentAssignmentApiService);
    }

    @Bean
    public TenantJobServicePort courierAssignmentRecoveryJobServicePort(
            final DepartmentAssignmentApiService departmentAssignmentApiService) {
        return new CourierAssignmentRecoveryJobServiceAdapter(departmentAssignmentApiService);
    }

    @Bean
    public TenantJobServicePort courierAssignmentRunCleanupJobServicePort(
            final DepartmentAssignmentApiService departmentAssignmentApiService) {
        return new CourierAssignmentRunCleanupJobServiceAdapter(departmentAssignmentApiService);
    }

    @Bean
    public TenantJobServicePort inactiveDepartmentArchiveJobServicePort(
            final DepartmentApiService departmentApiService,
            final TenantScopeExecutor tenantScopeExecutor) {
        return new InactiveDepartmentArchiveJobServiceAdapter(departmentApiService, tenantScopeExecutor);
    }

    @Bean
    public TenantJobServicePort driverLicenseValidationJobServicePort(
            final SupplierValidityApiService supplierValidityApiService) {
        return new DriverLicenseValidationJobServiceAdapter(supplierValidityApiService);
    }

    @Bean
    public TenantJobServicePort dangerousGoodValidationJobServicePort(
            final SupplierValidityApiService supplierValidityApiService) {
        return new DangerousGoodValidationJobServiceAdapter(supplierValidityApiService);
    }

    @Bean
    public DepartmentAssignmentRunServicePort departmentAssignmentRunServicePort(
            final DepartmentAssignmentApiService departmentAssignmentApiService) {
        return new DepartmentAssignmentRunServiceAdapter(departmentAssignmentApiService);
    }

    @Bean
    public TenantAdminActionPort tenantAdminActionPort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final List<TenantJobServicePort> tenantJobServicePorts,
            final DepartmentAssignmentRunServicePort departmentAssignmentRunServicePort) {
        return new TenantAdminActionPortImpl(tenantServicePort, new TenantJobRegistry(tenantJobServicePorts),
                departmentAssignmentRunServicePort);
    }

    @Bean
    public ReadModelRebuildPort readModelRebuildPort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final ReadModelRebuildServicePort readModelRebuildServicePort) {
        return new ReadModelRebuildPortImpl(tenantServicePort, readModelRebuildServicePort);
    }

    @Bean
    public TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort(
            final TenantConfigurationApiService tenantConfigurationApiService,
            final TenantScopeExecutor tenantScopeExecutor,
            final ObjectMapper objectMapper) {
        return new TenantShipmentSettingsServiceAdapter(tenantConfigurationApiService, tenantScopeExecutor,
                objectMapper);
    }

    @Bean
    public TenantSettingsPort tenantSettingsPort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort) {
        return new TenantSettingsPortImpl(tenantServicePort, tenantShipmentSettingsServicePort);
    }

    @Bean
    public WebMvcConfigurer maintenanceModeWebMvcConfigurer(final MaintenanceModePort maintenanceModePort,
                                                            final ObjectMapper objectMapper) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(final InterceptorRegistry registry) {
                registry.addInterceptor(new MaintenanceModeInterceptor(maintenanceModePort, objectMapper))
                        .order(Ordered.HIGHEST_PRECEDENCE);
            }
        };
    }
}
