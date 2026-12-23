package com.warehouse.organisationstructure.tenant;

import com.warehouse.organisationstructure.tenant.application.service.TenantCommandValidator;
import com.warehouse.organisationstructure.tenant.application.service.TenantIdAllocator;
import com.warehouse.organisationstructure.tenant.application.service.TenantProvisioningDetailsAssembler;
import java.time.Clock;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenant.application.service.TenantConfigurationResolver;
import com.warehouse.organisationstructure.tenant.domain.model.TenantFactory;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantConfigurationServiceAdapter;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.NoOpTenantConfigurationCache;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.application.listener.TenantDomainEventListener;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPortImpl;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantContextServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantDepartmentNotifyPort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantGeocodingConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantUserNotifyPort;
import com.warehouse.eventoutbox.infrastructure.adapter.secondary.SpringDomainEventPublisher;
import com.warehouse.organisationstructure.tenant.application.service.TenantService;
import com.warehouse.organisationstructure.tenant.application.service.TenantServiceImpl;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantReadRepository;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantContextServiceAdapter;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantRepositoryImpl;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.entity.TenantEntity;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationServiceImpl;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.TenantConfigurationReadRepository;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.TenantConfigurationRepositoryImpl;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.TenantConfigurationEntity;

@SpringBootTest(
        classes = TenantPortIntegrationTest.TenantPortIntegrationTestConfiguration.class,
        properties = {
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.datasource.url=jdbc:h2:mem:tenant-port-it;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver"
        }
)
@Transactional
class TenantPortIntegrationTest {

    @Autowired
    private TenantPort tenantPort;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private TenantConfigurationRepository tenantConfigurationRepository;

    @Autowired
    private TestDepartmentNotifyPort departmentNotifyPort;

    @Autowired
    private TestTenantConfigurationEventServicePort configurationEventServicePort;

    @Autowired
    private TestUserNotifyPort userNotifyPort;

    @AfterEach
    void tearDown() {
        departmentNotifyPort.snapshots.clear();
        configurationEventServicePort.snapshots.clear();
        userNotifyPort.snapshots.clear();
    }

    @Test
    void shouldCreateTenantAndHandleProvisioningEvent() {
        final TenantId tenantId = tenantPort.create(TenantTestFixtures.createCommand());

        final Tenant saved = tenantRepository.findById(tenantId).orElseThrow();
        assertEquals(TenantId.of(10000L), tenantId);
        assertEquals(new UserId(7001L), saved.getRegisteringUserId());
        assertEquals("Example Logistics", saved.getCompanyName());
        assertEquals(1, departmentNotifyPort.snapshots.size());
        assertEquals(1, configurationEventServicePort.snapshots.size());
        assertEquals(1, userNotifyPort.snapshots.size());
        assertEquals(tenantId, configurationEventServicePort.snapshots.getFirst().tenantId());
        assertEquals(tenantConfigurationRepository.findByTenantId(tenantId).orElseThrow()
                        .isEnabled(Feature.INTERNATIONAL_SHIPPING),
                configurationEventServicePort.configurations.getFirst().isEnabled(Feature.INTERNATIONAL_SHIPPING));
    }

    @Test
    void shouldUpdateTenantAndPersistConfiguration() {
        final TenantId tenantId = tenantPort.create(TenantTestFixtures.createCommand());
        final UpdateTenantCommand command = TenantTestFixtures.updateCommand();

        final TenantView updated = tenantPort.update(tenantId, command);

        assertEquals("Updated Logistics", updated.tenant().companyName());
        assertEquals(command.status(), updated.tenant().status());
        assertTrue(tenantConfigurationRepository.findByTenantId(tenantId).isPresent());
        assertFalse(tenantConfigurationRepository.findByTenantId(tenantId)
                .orElseThrow()
                .isEnabled(Feature.INTERNATIONAL_SHIPPING));
    }


    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableJpaRepositories(basePackageClasses = {
            TenantReadRepository.class,
            TenantConfigurationReadRepository.class
    })
    @EntityScan(basePackageClasses = {
            TenantEntity.class,
            TenantConfigurationEntity.class
    })
    static class TenantPortIntegrationTestConfiguration {

        @Bean
        TenantRepository tenantRepository(final TenantReadRepository tenantReadRepository) {
            return new TenantRepositoryImpl(tenantReadRepository);
        }

        @Bean
        TenantConfigurationRepository tenantConfigurationRepository(
                final TenantConfigurationReadRepository readRepository) {
            return new TenantConfigurationRepositoryImpl(readRepository, new NoOpTenantConfigurationCache());
        }

        @Bean
        TenantConfigurationService tenantConfigurationService(
                final TenantConfigurationRepository tenantConfigurationRepository) {
            return new TenantConfigurationServiceImpl(tenantConfigurationRepository);
        }

        @Bean
        TenantConfigurationServicePort tenantConfigurationServicePort(
                final TenantConfigurationService tenantConfigurationService) {
            return new TenantConfigurationServiceAdapter(tenantConfigurationService);
        }

        @Bean
        TenantConfigurationResolver tenantConfigurationResolver(
                final TenantConfigurationServicePort tenantConfigurationServicePort) {
            return new TenantConfigurationResolver(tenantConfigurationServicePort);
        }

        @Bean
        TenantService tenantService(final TenantRepository tenantRepository,
                                        final TenantConfigurationServicePort tenantConfigurationServicePort,
                                        final TenantConfigurationResolver tenantConfigurationResolver,
                                        final ApplicationEventPublisher applicationEventPublisher) {
            return new TenantServiceImpl(tenantRepository, tenantConfigurationServicePort,
                    tenantConfigurationResolver, new SpringDomainEventPublisher(applicationEventPublisher),
                    Clock.systemUTC());
        }

        @Bean
        TenantPort tenantPort(final TenantService tenantService, final TenantRepository tenantRepository) {
            return new TenantPortImpl(tenantService, new TenantFactory(Clock.systemUTC()),
                new TenantCommandValidator(), new TenantProvisioningDetailsAssembler(),
                new TenantIdAllocator(tenantRepository));
        }

        @Bean
        TestDepartmentNotifyPort testDepartmentNotifyPort() {
            return new TestDepartmentNotifyPort();
        }

        @Bean
        TestTenantConfigurationEventServicePort testTenantConfigurationEventServicePort() {
            return new TestTenantConfigurationEventServicePort();
        }

        @Bean
        TestGeocodingConfigurationEventServicePort testGeocodingConfigurationEventServicePort() {
            return new TestGeocodingConfigurationEventServicePort();
        }

        @Bean
        TestUserNotifyPort testUserNotifyPort() {
            return new TestUserNotifyPort();
        }

        @Bean
        TenantContextServicePort tenantContextServicePort() {
            return new TenantContextServiceAdapter(new TenantContext());
        }

        @Bean
        TenantDomainEventListener tenantDomainEventListener(
                final TestDepartmentNotifyPort departmentNotifyPort,
                final TestGeocodingConfigurationEventServicePort geocodingConfigurationEventServicePort,
                final TestTenantConfigurationEventServicePort configurationEventServicePort,
                final TestUserNotifyPort userNotifyPort,
                final TenantPort tenantPort,
                final TenantContextServicePort tenantContextServicePort,
                final TenantConfigurationResolver tenantConfigurationResolver) {
            return new TenantDomainEventListener(
                    departmentNotifyPort,
                    geocodingConfigurationEventServicePort,
                    configurationEventServicePort,
                    userNotifyPort,
                    tenantPort,
                    tenantContextServicePort,
                    tenantConfigurationResolver
            );
        }
    }

    static class TestDepartmentNotifyPort implements TenantDepartmentNotifyPort {
        private final List<TenantSnapshot> snapshots = new ArrayList<>();

        @Override
        public void notifyTenantCreated(final TenantSnapshot snapshot, final UserId adminUserId) {
            snapshots.add(snapshot);
        }
    }

    static class TestGeocodingConfigurationEventServicePort
            implements TenantGeocodingConfigurationEventServicePort {
        private final List<TenantSnapshot> snapshots = new ArrayList<>();

        @Override
        public void publishTenantCreated(final TenantSnapshot snapshot, final Instant timestamp) {
            snapshots.add(snapshot);
        }
    }

    static class TestTenantConfigurationEventServicePort implements TenantConfigurationEventServicePort {
        private final List<TenantSnapshot> snapshots = new ArrayList<>();
        private final List<TenantConfiguration> configurations = new ArrayList<>();

        @Override
        public void publishTenantCreated(final TenantSnapshot snapshot, final TenantConfiguration configuration,
                                           final Instant timestamp) {
            snapshots.add(snapshot);
            configurations.add(configuration);
        }
    }

    static class TestUserNotifyPort implements TenantUserNotifyPort {
        private final List<TenantSnapshot> snapshots = new ArrayList<>();

        @Override
        public UserId notifyTenantCreated(final TenantSnapshot snapshot,
                                            final Consumer<UserId> beforeUserCreated) {
            snapshots.add(snapshot);
            final UserId userId = new UserId(7001L);
            beforeUserCreated.accept(userId);
            return userId;
        }
    }
}
