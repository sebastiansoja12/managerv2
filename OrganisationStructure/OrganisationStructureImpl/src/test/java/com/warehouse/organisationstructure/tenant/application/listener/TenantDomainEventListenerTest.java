package com.warehouse.organisationstructure.tenant.application.listener;

import com.warehouse.organisationstructure.tenant.application.service.TenantCommandValidator;
import com.warehouse.organisationstructure.tenant.application.service.TenantIdAllocator;
import com.warehouse.organisationstructure.tenant.application.service.TenantProvisioningDetailsAssembler;
import java.time.Clock;
import static org.junit.jupiter.api.Assertions.assertSame;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenant.application.service.TenantConfigurationResolver;
import com.warehouse.organisationstructure.tenant.domain.model.TenantFactory;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPortImpl;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantConfigurationServiceAdapter;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.domain.event.TenantCreatedEvent;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantContextServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantDepartmentNotifyPort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantGeocodingConfigurationEventServicePort;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantUserNotifyPort;
import com.warehouse.organisationstructure.tenant.application.service.TenantService;
import com.warehouse.organisationstructure.tenant.application.service.TenantServiceImpl;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationServiceImpl;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantContextServiceAdapter;

class TenantDomainEventListenerTest {

    @Test
    void shouldProvisionTenantInTenantContext() {
        final InMemoryTenantRepository tenantRepository = new InMemoryTenantRepository();
        final InMemoryTenantConfigurationRepository configurationRepository =
                new InMemoryTenantConfigurationRepository();
        final TenantConfigurationServicePort configurationPort = new TenantConfigurationServiceAdapter(
                new TenantConfigurationServiceImpl(configurationRepository));
        final TenantConfigurationResolver configurationResolver = new TenantConfigurationResolver(configurationPort);
        final Clock clock = Clock.systemUTC();
        final TenantService tenantService = new TenantServiceImpl(
                tenantRepository,
                configurationPort,
                configurationResolver,
                event -> { },
                clock
        );
        final TenantPort tenantPort = new TenantPortImpl(tenantService, new TenantFactory(clock),
                new TenantCommandValidator(), new TenantProvisioningDetailsAssembler(),
                new TenantIdAllocator(tenantRepository));
        final List<String> provisioningInvocations = new ArrayList<>();
        final TestDepartmentNotifyPort departmentNotifyPort = new TestDepartmentNotifyPort(provisioningInvocations);
        final TestGeocodingConfigurationEventServicePort geocodingConfigurationEventServicePort =
                new TestGeocodingConfigurationEventServicePort(provisioningInvocations);
        final TestTenantConfigurationEventServicePort configurationEventServicePort =
                new TestTenantConfigurationEventServicePort();
        final TestUserNotifyPort userNotifyPort = new TestUserNotifyPort(
                new UserId(3333L),
                provisioningInvocations
        );
        final Tenant tenant = TenantTestFixtures.tenant();
        tenantRepository.save(tenant);
        final TenantConfiguration storedConfiguration = TenantTestFixtures.configuration();
        configurationRepository.save(tenant.getTenantId(), storedConfiguration);
        final Instant timestamp = Instant.now();
        final TenantDomainEventListener listener =
                new TenantDomainEventListener(
                        departmentNotifyPort,
                        geocodingConfigurationEventServicePort,
                        configurationEventServicePort,
                        userNotifyPort,
                        tenantPort,
                        tenantContextServicePort(),
                        configurationResolver
                );

        listener.handle(new TenantCreatedEvent(tenant.snapshot(), timestamp));

        assertEquals(1, departmentNotifyPort.snapshots.size());
        assertEquals(List.of("geocoding", "department", "user"), provisioningInvocations);
        assertEquals(new UserId(3333L), departmentNotifyPort.adminUserIds.getFirst());
        assertEquals(1, configurationEventServicePort.snapshots.size());
        assertEquals(tenant.getTenantId(), configurationEventServicePort.tenantIds.getFirst());
        assertEquals(new UserId(3333L), configurationEventServicePort.userIds.getFirst());
        assertEquals(timestamp, configurationEventServicePort.timestamps.getFirst());
        assertSame(storedConfiguration, configurationEventServicePort.configurations.getFirst());
        assertEquals(1, userNotifyPort.snapshots.size());
        assertEquals(new UserId(3333L), tenantRepository.findById(tenant.getTenantId())
                .orElseThrow()
                .getRegisteringUserId());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private TenantContextServicePort tenantContextServicePort() {
        return new TenantContextServiceAdapter(new TenantContext());
    }

    private static class TestDepartmentNotifyPort implements TenantDepartmentNotifyPort {
        private final List<TenantSnapshot> snapshots = new ArrayList<>();
        private final List<UserId> adminUserIds = new ArrayList<>();
        private final List<String> invocations;

        private TestDepartmentNotifyPort(final List<String> invocations) {
            this.invocations = invocations;
        }

        @Override
        public void notifyTenantCreated(final TenantSnapshot snapshot, final UserId adminUserId) {
            snapshots.add(snapshot);
            adminUserIds.add(adminUserId);
            invocations.add("department");
        }
    }

    private static class TestGeocodingConfigurationEventServicePort
            implements TenantGeocodingConfigurationEventServicePort {
        private final List<String> invocations;

        private TestGeocodingConfigurationEventServicePort(final List<String> invocations) {
            this.invocations = invocations;
        }

        @Override
        public void publishTenantCreated(final TenantSnapshot snapshot, final Instant timestamp) {
            invocations.add("geocoding");
        }
    }

    private static class TestTenantConfigurationEventServicePort
            implements TenantConfigurationEventServicePort {
        private final List<TenantSnapshot> snapshots = new ArrayList<>();
        private final List<TenantId> tenantIds = new ArrayList<>();
        private final List<UserId> userIds = new ArrayList<>();
        private final List<Instant> timestamps = new ArrayList<>();
        private final List<TenantConfiguration> configurations = new ArrayList<>();

        @Override
        public void publishTenantCreated(final TenantSnapshot snapshot, final TenantConfiguration configuration,
                                           final Instant timestamp) {
            snapshots.add(snapshot);
            configurations.add(configuration);
            timestamps.add(timestamp);
            final UsernameTenantPasswordAuthenticationToken authentication =
                    (UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
            tenantIds.add(authentication.getTenantId());
            userIds.add((UserId) authentication.getPrincipal());
        }
    }

    private static class TestUserNotifyPort implements TenantUserNotifyPort {
        private final UserId userId;
        private final List<String> invocations;
        private final List<TenantSnapshot> snapshots = new ArrayList<>();

        private TestUserNotifyPort(final UserId userId, final List<String> invocations) {
            this.userId = userId;
            this.invocations = invocations;
        }

        @Override
        public UserId notifyTenantCreated(final TenantSnapshot snapshot,
                                            final Consumer<UserId> beforeUserCreated) {
            snapshots.add(snapshot);
            beforeUserCreated.accept(userId);
            invocations.add("user");
            return userId;
        }
    }

    private static class InMemoryTenantRepository implements TenantRepository {
        private final Map<TenantId, Tenant> tenants = new LinkedHashMap<>();

        @Override
        public List<Tenant> findAll() {
            return new ArrayList<>(tenants.values());
        }

        @Override
        public Optional<Tenant> findById(final TenantId tenantId) {
            return Optional.ofNullable(tenants.get(tenantId));
        }

        @Override
        public Optional<Long> findMaxTenantIdValue() {
            return tenants.keySet().stream()
                    .map(TenantId::value)
                    .max(Long::compareTo);
        }

        @Override
        public boolean existsById(final TenantId tenantId) {
            return tenants.containsKey(tenantId);
        }

        @Override
        public void save(final Tenant tenant) {
            tenants.put(tenant.getTenantId(), tenant);
        }
    }

    private static class InMemoryTenantConfigurationRepository implements TenantConfigurationRepository {
        private final Map<TenantId, TenantConfiguration> configurations = new LinkedHashMap<>();

        @Override
        public Optional<TenantConfiguration> findByTenantId(final TenantId tenantId) {
            return Optional.ofNullable(configurations.get(tenantId));
        }

        @Override
        public TenantConfiguration save(final TenantId tenantId, final TenantConfiguration configuration) {
            configurations.put(tenantId, configuration);
            return configuration;
        }
    }
}
