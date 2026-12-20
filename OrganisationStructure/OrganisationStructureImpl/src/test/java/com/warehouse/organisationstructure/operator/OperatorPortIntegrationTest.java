package com.warehouse.organisationstructure.operator;

import com.warehouse.organisationstructure.operator.application.service.OperatorCommandValidator;
import com.warehouse.organisationstructure.operator.application.service.OperatorIdAllocator;
import com.warehouse.organisationstructure.operator.application.service.OperatorProvisioningDetailsAssembler;
import java.time.Clock;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.organisationstructure.operator.application.service.OperatorConfigurationResolver;
import com.warehouse.organisationstructure.operator.domain.model.OperatorFactory;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorConfigurationServiceAdapter;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.cache.NoOpOperatorConfigurationCache;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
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

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operator.application.listener.OperatorDomainEventListener;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.application.port.primary.OperatorPort;
import com.warehouse.organisationstructure.operator.application.port.primary.OperatorPortImpl;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationEventServicePort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorContextServicePort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorDepartmentNotifyPort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorGeocodingConfigurationEventServicePort;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorRepository;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorUserNotifyPort;
import com.warehouse.organisationstructure.operator.domain.registry.DomainContext;
import com.warehouse.organisationstructure.operator.application.service.OperatorService;
import com.warehouse.organisationstructure.operator.application.service.OperatorServiceImpl;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorReadRepository;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorContextServiceAdapter;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorRepositoryImpl;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.entity.OperatorEntity;
import com.warehouse.organisationstructure.operatorconfiguration.domain.port.secondary.OperatorConfigurationRepository;
import com.warehouse.organisationstructure.operatorconfiguration.domain.service.OperatorConfigurationService;
import com.warehouse.organisationstructure.operatorconfiguration.domain.service.OperatorConfigurationServiceImpl;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.OperatorConfigurationReadRepository;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.OperatorConfigurationRepositoryImpl;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.entity.OperatorConfigurationEntity;

@SpringBootTest(
        classes = OperatorPortIntegrationTest.OperatorPortIntegrationTestConfiguration.class,
        properties = {
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.datasource.url=jdbc:h2:mem:operator-port-it;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver"
        }
)
@Transactional
class OperatorPortIntegrationTest {

    @Autowired
    private OperatorPort operatorPort;

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private OperatorConfigurationRepository operatorConfigurationRepository;

    @Autowired
    private TestDepartmentNotifyPort departmentNotifyPort;

    @Autowired
    private TestOperatorConfigurationEventServicePort configurationEventServicePort;

    @Autowired
    private TestUserNotifyPort userNotifyPort;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @BeforeEach
    void setUp() {
        setEventPublisher(applicationEventPublisher);
    }

    @AfterEach
    void tearDown() {
        setEventPublisher(null);
        departmentNotifyPort.snapshots.clear();
        configurationEventServicePort.snapshots.clear();
        userNotifyPort.snapshots.clear();
    }

    @Test
    void shouldCreateOperatorAndHandleProvisioningEvent() {
        final OperatorId operatorId = operatorPort.create(OperatorTestFixtures.createCommand());

        final Operator saved = operatorRepository.findById(operatorId).orElseThrow();
        assertEquals(OperatorId.of(10000L), operatorId);
        assertEquals(new UserId(7001L), saved.getRegisteringUserId());
        assertEquals("Example Logistics", saved.getCompanyName());
        assertEquals(1, departmentNotifyPort.snapshots.size());
        assertEquals(1, configurationEventServicePort.snapshots.size());
        assertEquals(1, userNotifyPort.snapshots.size());
        assertEquals(operatorId, configurationEventServicePort.snapshots.getFirst().operatorId());
        assertEquals(operatorConfigurationRepository.findByOperatorId(operatorId).orElseThrow()
                        .isEnabled(Feature.INTERNATIONAL_SHIPPING),
                configurationEventServicePort.configurations.getFirst().isEnabled(Feature.INTERNATIONAL_SHIPPING));
    }

    @Test
    void shouldUpdateOperatorAndPersistConfiguration() {
        final OperatorId operatorId = operatorPort.create(OperatorTestFixtures.createCommand());
        final UpdateOperatorCommand command = OperatorTestFixtures.updateCommand();

        final OperatorView updated = operatorPort.update(operatorId, command);

        assertEquals("Updated Logistics", updated.operator().companyName());
        assertEquals(command.status(), updated.operator().status());
        assertTrue(operatorConfigurationRepository.findByOperatorId(operatorId).isPresent());
        assertFalse(operatorConfigurationRepository.findByOperatorId(operatorId)
                .orElseThrow()
                .isEnabled(Feature.INTERNATIONAL_SHIPPING));
    }

    private void setEventPublisher(final ApplicationEventPublisher publisher) {
        try {
            final Field field = DomainContext.class.getDeclaredField("eventPublisher");
            field.setAccessible(true);
            field.set(null, publisher);
        } catch (final ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableJpaRepositories(basePackageClasses = {
            OperatorReadRepository.class,
            OperatorConfigurationReadRepository.class
    })
    @EntityScan(basePackageClasses = {
            OperatorEntity.class,
            OperatorConfigurationEntity.class
    })
    static class OperatorPortIntegrationTestConfiguration {

        @Bean
        DomainContext domainContext() {
            return new DomainContext();
        }

        @Bean
        OperatorRepository operatorRepository(final OperatorReadRepository operatorReadRepository) {
            return new OperatorRepositoryImpl(operatorReadRepository);
        }

        @Bean
        OperatorConfigurationRepository operatorConfigurationRepository(
                final OperatorConfigurationReadRepository readRepository) {
            return new OperatorConfigurationRepositoryImpl(readRepository, new NoOpOperatorConfigurationCache());
        }

        @Bean
        OperatorConfigurationService operatorConfigurationService(
                final OperatorConfigurationRepository operatorConfigurationRepository) {
            return new OperatorConfigurationServiceImpl(operatorConfigurationRepository);
        }

        @Bean
        OperatorConfigurationServicePort operatorConfigurationServicePort(
                final OperatorConfigurationService operatorConfigurationService) {
            return new OperatorConfigurationServiceAdapter(operatorConfigurationService);
        }

        @Bean
        OperatorConfigurationResolver operatorConfigurationResolver(
                final OperatorConfigurationServicePort operatorConfigurationServicePort) {
            return new OperatorConfigurationResolver(operatorConfigurationServicePort);
        }

        @Bean
        OperatorService operatorService(final OperatorRepository operatorRepository,
                                        final OperatorConfigurationServicePort operatorConfigurationServicePort,
                                        final OperatorConfigurationResolver operatorConfigurationResolver) {
            return new OperatorServiceImpl(operatorRepository, operatorConfigurationServicePort,
                    operatorConfigurationResolver, Clock.systemUTC());
        }

        @Bean
        OperatorPort operatorPort(final OperatorService operatorService, final OperatorRepository operatorRepository) {
            return new OperatorPortImpl(operatorService, new OperatorFactory(Clock.systemUTC()),
                new OperatorCommandValidator(), new OperatorProvisioningDetailsAssembler(),
                new OperatorIdAllocator(operatorRepository));
        }

        @Bean
        TestDepartmentNotifyPort testDepartmentNotifyPort() {
            return new TestDepartmentNotifyPort();
        }

        @Bean
        TestOperatorConfigurationEventServicePort testOperatorConfigurationEventServicePort() {
            return new TestOperatorConfigurationEventServicePort();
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
        OperatorContextServicePort operatorContextServicePort() {
            return new OperatorContextServiceAdapter(new OperatorContext());
        }

        @Bean
        OperatorDomainEventListener operatorDomainEventListener(
                final TestDepartmentNotifyPort departmentNotifyPort,
                final TestGeocodingConfigurationEventServicePort geocodingConfigurationEventServicePort,
                final TestOperatorConfigurationEventServicePort configurationEventServicePort,
                final TestUserNotifyPort userNotifyPort,
                final OperatorPort operatorPort,
                final OperatorContextServicePort operatorContextServicePort,
                final OperatorConfigurationResolver operatorConfigurationResolver) {
            return new OperatorDomainEventListener(
                    departmentNotifyPort,
                    geocodingConfigurationEventServicePort,
                    configurationEventServicePort,
                    userNotifyPort,
                    operatorPort,
                    operatorContextServicePort,
                    operatorConfigurationResolver
            );
        }
    }

    static class TestDepartmentNotifyPort implements OperatorDepartmentNotifyPort {
        private final List<OperatorSnapshot> snapshots = new ArrayList<>();

        @Override
        public void notifyOperatorCreated(final OperatorSnapshot snapshot, final UserId adminUserId) {
            snapshots.add(snapshot);
        }
    }

    static class TestGeocodingConfigurationEventServicePort
            implements OperatorGeocodingConfigurationEventServicePort {
        private final List<OperatorSnapshot> snapshots = new ArrayList<>();

        @Override
        public void publishOperatorCreated(final OperatorSnapshot snapshot, final Instant timestamp) {
            snapshots.add(snapshot);
        }
    }

    static class TestOperatorConfigurationEventServicePort implements OperatorConfigurationEventServicePort {
        private final List<OperatorSnapshot> snapshots = new ArrayList<>();
        private final List<OperatorConfiguration> configurations = new ArrayList<>();

        @Override
        public void publishOperatorCreated(final OperatorSnapshot snapshot, final OperatorConfiguration configuration,
                                           final Instant timestamp) {
            snapshots.add(snapshot);
            configurations.add(configuration);
        }
    }

    static class TestUserNotifyPort implements OperatorUserNotifyPort {
        private final List<OperatorSnapshot> snapshots = new ArrayList<>();

        @Override
        public UserId notifyOperatorCreated(final OperatorSnapshot snapshot,
                                            final Consumer<UserId> beforeUserCreated) {
            snapshots.add(snapshot);
            final UserId userId = new UserId(7001L);
            beforeUserCreated.accept(userId);
            return userId;
        }
    }
}
