package com.warehouse.process.application.port.primary;

import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.clock;
import static com.warehouse.process.ProcessHubTestFixtures.deviceInformation;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.randomProcessId;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ContentFormat;
import com.warehouse.commonassets.enumeration.ExchangeOutcome;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TraceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RegisterServiceExchangeCommand;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.port.secondary.TenantContextPort;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.service.InFlightProcessService;
import com.warehouse.process.application.service.ProcessLogStoreService;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessDeliveryCollected;
import com.warehouse.process.domain.event.ProcessDeliveryCompleted;
import com.warehouse.process.domain.event.ProcessDeliveryMissed;
import com.warehouse.process.domain.event.ProcessDeliveryRejected;
import com.warehouse.process.domain.event.ProcessDeliveryReturned;
import com.warehouse.process.domain.event.ProcessExchangeRegistered;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessHandoverTokenVerified;
import com.warehouse.process.domain.event.ProcessPalletScanned;
import com.warehouse.process.domain.event.ProcessPalletUnloaded;
import com.warehouse.process.domain.event.ProcessReturnTokenRedeemed;
import com.warehouse.process.domain.event.ProcessReturnTokenValidated;
import com.warehouse.process.domain.event.ProcessShipmentAccepted;
import com.warehouse.process.domain.event.ProcessShipmentCollected;
import com.warehouse.process.domain.event.ProcessShipmentHandedOver;
import com.warehouse.process.domain.event.ProcessShipmentHandoverRejected;
import com.warehouse.process.domain.event.ProcessShipmentRejected;
import com.warehouse.process.domain.event.ProcessShipmentReturned;
import com.warehouse.process.domain.event.ProcessShipmentSentOutForDelivery;
import com.warehouse.process.domain.event.ProcessSupplierAssigned;
import com.warehouse.process.domain.event.ProcessTenantConfigurationRetrieved;
import com.warehouse.process.domain.event.ProcessShipmentIdentified;
import com.warehouse.process.domain.event.ProcessDeliveryAttemptNotified;
import com.warehouse.process.domain.event.ProcessDeliveryInstructionRetrieved;
import com.warehouse.process.domain.event.ProcessSupplierConfigurationRetrieved;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.model.ProcessLogFactory;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ServiceExchange;

class ProcessPortImplTest {

    private static final ServiceType SOURCE = ServiceType.DELIVERY_OPERATION;
    private static final ServiceType TARGET = ServiceType.SHIPMENT_MANAGEMENT;
    private static final ProcessType PROCESS_TYPE = ProcessType.RETURN;
    private static final ServiceExchange EXCHANGE = new ServiceExchange(SOURCE, TARGET, PROCESS_TYPE, "request",
            "response", "fault", ProblemCode.DELIVERY_NOT_FOUND, CREATED_AT.minusMillis(250), CREATED_AT.minusMillis(50),
            new TraceId("trace-1"));

    private final ProcessRepository processRepository = mock(ProcessRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final CurrentUserServicePort currentUserServicePort = mock(CurrentUserServicePort.class);
    private final TenantContextPort tenantContextPort = mock(TenantContextPort.class);

    private final ProcessPortImpl port = new ProcessPortImpl(new ProcessLogFactory(clock()),
            new InFlightProcessService(new ProcessLogStoreService(processRepository, domainEventPublisher),
                    tenantContextPort, clock()), currentUserServicePort, clock());

    @Test
    void shouldStoreInitializedProcessAndPublishProcessCreated() {
        final ProcessId processId = port.initialize(new InitializeProcessCommand("request", deviceInformation(USER_ID)));

        final ArgumentCaptor<ProcessLog> saved = ArgumentCaptor.forClass(ProcessLog.class);
        verify(processRepository).save(saved.capture());
        assertThat(saved.getValue().processId()).isEqualTo(processId);
        final ArgumentCaptor<DomainEvent> event = ArgumentCaptor.forClass(DomainEvent.class);
        verify(domainEventPublisher).publish(event.capture());
        assertThat(event.getValue()).isInstanceOf(ProcessCreated.class);
    }

    @Test
    void shouldSaveFinishedProcessAndPublishProcessFinished() {
        final ProcessLog processLog = processLog();
        when(processRepository.findByIdForUpdate(processLog.processId())).thenReturn(Optional.of(processLog));

        port.finish(new FinishProcessCommand(processLog.processId(), ProcessStatus.SUCCESS, null));

        verify(processRepository).save(processLog);
        final ArgumentCaptor<DomainEvent> event = ArgumentCaptor.forClass(DomainEvent.class);
        verify(domainEventPublisher).publish(event.capture());
        assertThat(event.getValue()).isInstanceOf(ProcessFinished.class);
        assertThat(processLog.snapshot().status()).isEqualTo(ProcessStatus.SUCCESS);
    }

    @Test
    void shouldPublishProcessShipmentRejectedWithRegisteredRejection() {
        final ProcessLog processLog = processLog();
        when(processRepository.findByIdForUpdate(processLog.processId())).thenReturn(Optional.of(processLog));
        when(currentUserServicePort.getCurrentUserId()).thenReturn(USER_ID);

        port.registerShipmentRejection(new RegisterServiceExchangeCommand(processLog.processId(),
                shipmentRejected("request", "response", null)));

        verify(processRepository).save(processLog);
        final ArgumentCaptor<DomainEvent> event = ArgumentCaptor.forClass(DomainEvent.class);
        verify(domainEventPublisher).publish(event.capture());
        assertThat(event.getValue()).isInstanceOfSatisfying(ProcessShipmentRejected.class, rejected -> {
            assertThat(rejected.getExchange()).isEqualTo(shipmentRejected("request", "response", null));
            assertThat(rejected.getSnapshot().communicationLogs())
                    .extracting(CommunicationLogState::createdBy)
                    .containsExactly(USER_ID);
        });
    }

    @ParameterizedTest
    @MethodSource("registrations")
    void shouldRegisterExchangeWithCurrentUserAndPublishDedicatedEvent(
            final BiConsumer<ProcessPort, ProcessId> registration,
            final Class<? extends DomainEvent> expectedEvent,
            final UserId expectedUser) {
        final ProcessLog processLog = processLog();
        when(processRepository.findByIdForUpdate(processLog.processId())).thenReturn(Optional.of(processLog));
        when(currentUserServicePort.getCurrentUserId()).thenReturn(USER_ID);

        registration.accept(port, processLog.processId());

        verify(processRepository).save(processLog);
        final ArgumentCaptor<DomainEvent> event = ArgumentCaptor.forClass(DomainEvent.class);
        verify(domainEventPublisher).publish(event.capture());
        assertThat(event.getValue()).isExactlyInstanceOf(expectedEvent);
        assertThat(((ProcessExchangeRegistered) event.getValue()).getExchange()).isEqualTo(EXCHANGE);
        final CommunicationLogState communicationLog = processLog.snapshot().communicationLogs().getFirst();
        assertThat(communicationLog.createdBy()).isEqualTo(expectedUser);
        assertThat(communicationLog.processType()).isEqualTo(PROCESS_TYPE);
        assertThat(communicationLog.sourceService()).isEqualTo(SOURCE);
        assertThat(communicationLog.targetService()).isEqualTo(TARGET);
        assertThat(communicationLog.request()).isEqualTo("request");
        assertThat(communicationLog.response()).isEqualTo("response");
        assertThat(communicationLog.faultDescription()).isEqualTo("fault");
        assertThat(communicationLog.outcome()).isEqualTo(ExchangeOutcome.FAILURE);
        assertThat(communicationLog.problemCode()).isEqualTo(ProblemCode.DELIVERY_NOT_FOUND);
        assertThat(communicationLog.contentFormat()).isEqualTo(ContentFormat.TEXT);
        assertThat(communicationLog.startedAt()).isEqualTo(CREATED_AT.minusMillis(250));
        assertThat(communicationLog.finishedAt()).isEqualTo(CREATED_AT.minusMillis(50));
        assertThat(communicationLog.createdAt()).isEqualTo(CREATED_AT);
        assertThat(communicationLog.updatedBy()).isEqualTo(expectedUser);
        assertThat(communicationLog.traceId()).isEqualTo(new TraceId("trace-1"));
    }

    private static Stream<Arguments> registrations() {
        return Stream.of(
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerPalletScan(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessPalletScanned.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerPalletUnload(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessPalletUnloaded.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerDeliveryReturn(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryReturned.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerDeliveryRejection(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryRejected.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerDeliveryMiss(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryMissed.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerDeliveryCollect(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryCollected.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerDeliveryCompletion(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryCompleted.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerSupplierAssignment(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessSupplierAssigned.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerSupplierConfiguration(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessSupplierConfigurationRetrieved.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerTenantConfiguration(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessTenantConfigurationRetrieved.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentIdentification(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentIdentified.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port
                                .registerDeliveryAttemptNotification(
                                        new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryAttemptNotified.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerDeliveryInstruction(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessDeliveryInstructionRetrieved.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentAcceptance(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentAccepted.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentOutForDelivery(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentSentOutForDelivery.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentCollect(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentCollected.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentHandover(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentHandedOver.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentHandoverRejection(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentHandoverRejected.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerHandoverTokenVerification(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessHandoverTokenVerified.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerReturnTokenValidation(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessReturnTokenValidated.class, USER_ID),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerReturnTokenRedemption(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessReturnTokenRedeemed.class, null),
                arguments((BiConsumer<ProcessPort, ProcessId>) (port, processId) -> port.registerShipmentReturn(
                                new RegisterServiceExchangeCommand(processId, EXCHANGE)),
                        ProcessShipmentReturned.class, USER_ID));
    }

    @Test
    void shouldSkipChangeOfUnknownProcess() {
        when(processRepository.findByIdForUpdate(any())).thenReturn(Optional.empty());

        port.finish(new FinishProcessCommand(randomProcessId(), ProcessStatus.FAILURE, "fault"));

        verify(processRepository, never()).save(any());
        verify(domainEventPublisher, never()).publish(any());
    }
}
