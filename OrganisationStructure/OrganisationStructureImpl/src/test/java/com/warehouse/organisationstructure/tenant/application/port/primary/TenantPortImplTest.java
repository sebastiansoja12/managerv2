package com.warehouse.organisationstructure.tenant.application.port.primary;

import com.warehouse.organisationstructure.tenant.application.service.TenantCommandValidator;
import com.warehouse.organisationstructure.tenant.application.service.TenantIdAllocator;
import com.warehouse.organisationstructure.tenant.application.service.TenantProvisioningDetailsAssembler;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.mockito.InOrder;
import org.mockito.ArgumentCaptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.junit.jupiter.api.Assertions.assertSame;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenant.application.service.TenantConfigurationResolver;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.model.TenantFactory;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.TenantConfigurationServiceAdapter;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.domain.event.TenantChangedEvent;
import com.warehouse.organisationstructure.tenant.domain.event.TenantCreatedEvent;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenant.application.service.TenantService;
import com.warehouse.organisationstructure.tenant.application.service.TenantServiceImpl;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantPortImplTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-21T09:00:00Z"), ZoneOffset.UTC);

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private TenantConfigurationRepository tenantConfigurationRepository;

    @Mock
    private DomainEventPublisher eventPublisher;

    private TenantPort tenantPort;

    @BeforeEach
    void setUp() {
        final TenantConfigurationService configurationService =
                new TenantConfigurationServiceImpl(tenantConfigurationRepository);
        final TenantConfigurationServicePort configurationPort =
                new TenantConfigurationServiceAdapter(configurationService);
        final TenantService tenantService = new TenantServiceImpl(tenantRepository, configurationPort,
                new TenantConfigurationResolver(configurationPort), eventPublisher, CLOCK);
        tenantPort = new TenantPortImpl(tenantService, new TenantFactory(CLOCK),
                new TenantCommandValidator(), new TenantProvisioningDetailsAssembler(),
                new TenantIdAllocator(tenantRepository));
    }

    @Test
    void shouldCreateTenantUsingRealService() {
        when(tenantRepository.findMaxTenantIdValue()).thenReturn(Optional.of(10004L));
        when(tenantRepository.existsById(TenantId.of(10005L))).thenReturn(false);

        final TenantId tenantId = tenantPort.create(TenantTestFixtures.createCommand());

        assertEquals(TenantId.of(10005L), tenantId);
        verify(tenantRepository).save(argThat(tenant ->
                tenant.getTenantId().equals(tenantId)
                        && tenant.getRegisteringUserId() == null
                        && tenant.getProvisioningDetails() != null
                        && "WRO-1".equals(tenant.getProvisioningDetails().firstDepartment().departmentCode())
        ));
        verify(eventPublisher).publish(org.mockito.ArgumentMatchers.argThat(event ->
                event instanceof TenantCreatedEvent createdEvent
                        && createdEvent.getSnapshot().tenantId().equals(tenantId)
        ));
    }

    @Test
    void shouldUpdateTenantUsingRealServices() {
        final Tenant existingTenant = TenantTestFixtures.tenant();
        final UpdateTenantCommand command = TenantTestFixtures.updateCommand();
        when(tenantRepository.findById(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.of(existingTenant));
        when(tenantConfigurationRepository.findByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(command.configuration()));
        when(tenantConfigurationRepository.save(TenantTestFixtures.TENANT_ID, command.configuration()))
                .thenReturn(command.configuration());

        final TenantView updatedTenant = tenantPort.update(TenantTestFixtures.TENANT_ID, command);

        assertEquals("Updated Logistics", updatedTenant.tenant().companyName());
        assertEquals(command.taxId(), updatedTenant.tenant().taxId());
        assertEquals(command.status(), updatedTenant.tenant().status());
        assertSame(command.configuration(), updatedTenant.configuration());
        verify(tenantRepository).save(existingTenant);
        verify(tenantConfigurationRepository).save(TenantTestFixtures.TENANT_ID, command.configuration());
        verify(eventPublisher).publish(org.mockito.ArgumentMatchers.argThat(event ->
                event instanceof TenantChangedEvent changedEvent
                        && changedEvent.getSnapshot().tenantId().equals(TenantTestFixtures.TENANT_ID)
        ));
    }

    @Test
    void shouldSaveDefaultConfigurationWhenCreateCommandHasNone() {
        final CreateTenantCommand source = TenantTestFixtures.createCommand();
        final CreateTenantCommand command = new CreateTenantCommand(source.userFirstName(), source.userLastName(),
                source.username(), source.password(), source.language(), source.email(), source.taxId(),
                source.supportsLockers(), source.supportsInternationalShipping(), source.supportsCashOnDelivery(),
                source.contactPhone(), source.contactEmail(), source.companyName(), source.contractStartDate(),
                source.contractEndDate(), source.foundedDate(), null, source.geocodingConfiguration(),
                source.firstDepartment());
        when(tenantRepository.findMaxTenantIdValue()).thenReturn(Optional.empty());

        final TenantId tenantId = tenantPort.create(command);

        final ArgumentCaptor<TenantConfiguration> saved = ArgumentCaptor.forClass(TenantConfiguration.class);
        verify(tenantConfigurationRepository).save(eq(tenantId), saved.capture());
        assertThat(saved.getValue()).isEqualToComparingFieldByFieldRecursively(TenantConfiguration.defaultFor(
                source.supportsInternationalShipping(), source.supportsCashOnDelivery(), source.supportsLockers()));
    }

    @Test
    void shouldSaveConfigurationBeforePublishingCreatedEvent() {
        when(tenantRepository.findMaxTenantIdValue()).thenReturn(Optional.empty());

        final CreateTenantCommand command = TenantTestFixtures.createCommand();

        final TenantId tenantId = tenantPort.create(command);

        final InOrder inOrder = inOrder(tenantConfigurationRepository, eventPublisher);
        inOrder.verify(tenantConfigurationRepository).save(tenantId, command.configuration());
        inOrder.verify(eventPublisher).publish(org.mockito.ArgumentMatchers.argThat(
                event -> event instanceof TenantCreatedEvent));
    }

    @Test
    void shouldReturnDefaultConfigurationInViewWhenNoneStored() {
        final Tenant tenant = TenantTestFixtures.tenant();
        when(tenantRepository.findById(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.of(tenant));
        when(tenantConfigurationRepository.findByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.empty());

        final TenantView view = tenantPort.getById(TenantTestFixtures.TENANT_ID);

        assertThat(view.configuration()).isEqualToComparingFieldByFieldRecursively(TenantConfiguration.defaultFor(
                tenant.isSupportsInternationalShipping(), tenant.isSupportsCashOnDelivery(),
                tenant.isSupportsLockers()));
    }

    @Test
    void shouldRejectCreateCommandWithoutFirstDepartment() {
        final IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> tenantPort.create(new CreateTenantCommand(
                        "Jan",
                        "Kowalski",
                        "j.kowalski",
                        "secret",
                        "pl",
                        "jan.kowalski@example.com",
                        TenantTestFixtures.TAX_ID,
                        true,
                        true,
                        false,
                        "+48123123123",
                        "ops@example.com",
                        "Example Logistics",
                        TenantTestFixtures.CONTRACT_START,
                        TenantTestFixtures.CONTRACT_END,
                        TenantTestFixtures.FOUNDED_DATE,
                        TenantTestFixtures.configuration(),
                        null,
                        null
                ))
        );

        assertEquals("First department data is required to create tenant", exception.getMessage());
    }

}
