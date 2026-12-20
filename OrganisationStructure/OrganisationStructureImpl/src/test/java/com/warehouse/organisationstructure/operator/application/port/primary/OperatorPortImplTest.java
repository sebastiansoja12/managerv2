package com.warehouse.organisationstructure.operator.application.port.primary;

import com.warehouse.organisationstructure.operator.application.service.OperatorCommandValidator;
import com.warehouse.organisationstructure.operator.application.service.OperatorIdAllocator;
import com.warehouse.organisationstructure.operator.application.service.OperatorProvisioningDetailsAssembler;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.mockito.InOrder;
import org.mockito.ArgumentCaptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.junit.jupiter.api.Assertions.assertSame;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.organisationstructure.operator.application.service.OperatorConfigurationResolver;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.model.OperatorFactory;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.OperatorConfigurationServiceAdapter;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operator.domain.event.OperatorChangedEvent;
import com.warehouse.organisationstructure.operator.domain.event.OperatorCreatedEvent;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorRepository;
import com.warehouse.organisationstructure.operator.domain.registry.DomainContext;
import com.warehouse.organisationstructure.operator.application.service.OperatorService;
import com.warehouse.organisationstructure.operator.application.service.OperatorServiceImpl;
import com.warehouse.organisationstructure.operatorconfiguration.domain.port.secondary.OperatorConfigurationRepository;
import com.warehouse.organisationstructure.operatorconfiguration.domain.service.OperatorConfigurationService;
import com.warehouse.organisationstructure.operatorconfiguration.domain.service.OperatorConfigurationServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperatorPortImplTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-21T09:00:00Z"), ZoneOffset.UTC);

    @Mock
    private OperatorRepository operatorRepository;

    @Mock
    private OperatorConfigurationRepository operatorConfigurationRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private OperatorPort operatorPort;

    @BeforeEach
    void setUp() {
        final OperatorConfigurationService configurationService =
                new OperatorConfigurationServiceImpl(operatorConfigurationRepository);
        final OperatorConfigurationServicePort configurationPort =
                new OperatorConfigurationServiceAdapter(configurationService);
        final OperatorService operatorService = new OperatorServiceImpl(operatorRepository, configurationPort,
                new OperatorConfigurationResolver(configurationPort), CLOCK);
        operatorPort = new OperatorPortImpl(operatorService, new OperatorFactory(CLOCK),
                new OperatorCommandValidator(), new OperatorProvisioningDetailsAssembler(),
                new OperatorIdAllocator(operatorRepository));
        setEventPublisher(eventPublisher);
    }

    @AfterEach
    void tearDown() {
        setEventPublisher(null);
    }

    @Test
    void shouldCreateOperatorUsingRealService() {
        when(operatorRepository.findMaxOperatorIdValue()).thenReturn(Optional.of(10004L));
        when(operatorRepository.existsById(OperatorId.of(10005L))).thenReturn(false);

        final OperatorId operatorId = operatorPort.create(OperatorTestFixtures.createCommand());

        assertEquals(OperatorId.of(10005L), operatorId);
        verify(operatorRepository).save(argThat(operator ->
                operator.getOperatorId().equals(operatorId)
                        && operator.getRegisteringUserId() == null
                        && operator.getProvisioningDetails() != null
                        && "WRO-1".equals(operator.getProvisioningDetails().firstDepartment().departmentCode())
        ));
        verify(eventPublisher).publishEvent(org.mockito.ArgumentMatchers.<Object>argThat(event ->
                event instanceof OperatorCreatedEvent createdEvent
                        && createdEvent.getSnapshot().operatorId().equals(operatorId)
        ));
    }

    @Test
    void shouldUpdateOperatorUsingRealServices() {
        final Operator existingOperator = OperatorTestFixtures.operator();
        final UpdateOperatorCommand command = OperatorTestFixtures.updateCommand();
        when(operatorRepository.findById(OperatorTestFixtures.OPERATOR_ID)).thenReturn(Optional.of(existingOperator));
        when(operatorConfigurationRepository.findByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(command.configuration()));
        when(operatorConfigurationRepository.save(OperatorTestFixtures.OPERATOR_ID, command.configuration()))
                .thenReturn(command.configuration());

        final OperatorView updatedOperator = operatorPort.update(OperatorTestFixtures.OPERATOR_ID, command);

        assertEquals("Updated Logistics", updatedOperator.operator().companyName());
        assertEquals(command.taxId(), updatedOperator.operator().taxId());
        assertEquals(command.status(), updatedOperator.operator().status());
        assertSame(command.configuration(), updatedOperator.configuration());
        verify(operatorRepository).save(existingOperator);
        verify(operatorConfigurationRepository).save(OperatorTestFixtures.OPERATOR_ID, command.configuration());
        verify(eventPublisher).publishEvent(org.mockito.ArgumentMatchers.<Object>argThat(event ->
                event instanceof OperatorChangedEvent changedEvent
                        && changedEvent.getSnapshot().operatorId().equals(OperatorTestFixtures.OPERATOR_ID)
        ));
    }

    @Test
    void shouldSaveDefaultConfigurationWhenCreateCommandHasNone() {
        final CreateOperatorCommand source = OperatorTestFixtures.createCommand();
        final CreateOperatorCommand command = new CreateOperatorCommand(source.userFirstName(), source.userLastName(),
                source.username(), source.password(), source.language(), source.email(), source.taxId(),
                source.supportsLockers(), source.supportsInternationalShipping(), source.supportsCashOnDelivery(),
                source.contactPhone(), source.contactEmail(), source.companyName(), source.contractStartDate(),
                source.contractEndDate(), source.foundedDate(), null, source.geocodingConfiguration(),
                source.firstDepartment());
        when(operatorRepository.findMaxOperatorIdValue()).thenReturn(Optional.empty());

        final OperatorId operatorId = operatorPort.create(command);

        final ArgumentCaptor<OperatorConfiguration> saved = ArgumentCaptor.forClass(OperatorConfiguration.class);
        verify(operatorConfigurationRepository).save(eq(operatorId), saved.capture());
        assertThat(saved.getValue()).isEqualToComparingFieldByFieldRecursively(OperatorConfiguration.defaultFor(
                source.supportsInternationalShipping(), source.supportsCashOnDelivery(), source.supportsLockers()));
    }

    @Test
    void shouldSaveConfigurationBeforePublishingCreatedEvent() {
        when(operatorRepository.findMaxOperatorIdValue()).thenReturn(Optional.empty());

        final CreateOperatorCommand command = OperatorTestFixtures.createCommand();

        final OperatorId operatorId = operatorPort.create(command);

        final InOrder inOrder = inOrder(operatorConfigurationRepository, eventPublisher);
        inOrder.verify(operatorConfigurationRepository).save(operatorId, command.configuration());
        inOrder.verify(eventPublisher).publishEvent(org.mockito.ArgumentMatchers.<Object>argThat(
                event -> event instanceof OperatorCreatedEvent));
    }

    @Test
    void shouldReturnDefaultConfigurationInViewWhenNoneStored() {
        final Operator operator = OperatorTestFixtures.operator();
        when(operatorRepository.findById(OperatorTestFixtures.OPERATOR_ID)).thenReturn(Optional.of(operator));
        when(operatorConfigurationRepository.findByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.empty());

        final OperatorView view = operatorPort.getById(OperatorTestFixtures.OPERATOR_ID);

        assertThat(view.configuration()).isEqualToComparingFieldByFieldRecursively(OperatorConfiguration.defaultFor(
                operator.isSupportsInternationalShipping(), operator.isSupportsCashOnDelivery(),
                operator.isSupportsLockers()));
    }

    @Test
    void shouldRejectCreateCommandWithoutFirstDepartment() {
        final IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> operatorPort.create(new CreateOperatorCommand(
                        "Jan",
                        "Kowalski",
                        "j.kowalski",
                        "secret",
                        "pl",
                        "jan.kowalski@example.com",
                        OperatorTestFixtures.TAX_ID,
                        true,
                        true,
                        false,
                        "+48123123123",
                        "ops@example.com",
                        "Example Logistics",
                        OperatorTestFixtures.CONTRACT_START,
                        OperatorTestFixtures.CONTRACT_END,
                        OperatorTestFixtures.FOUNDED_DATE,
                        OperatorTestFixtures.configuration(),
                        null,
                        null
                ))
        );

        assertEquals("First department data is required to create operator", exception.getMessage());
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
}
