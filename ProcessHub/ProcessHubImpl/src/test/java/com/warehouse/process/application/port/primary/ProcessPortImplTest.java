package com.warehouse.process.application.port.primary;

import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.clock;
import static com.warehouse.process.ProcessHubTestFixtures.deviceInformation;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.randomProcessId;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentRejectionCommand;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.domain.event.ProcessChanged;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.model.ProcessLogFactory;

class ProcessPortImplTest {

    private final ProcessRepository processRepository = mock(ProcessRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);

    private final ProcessPortImpl port = new ProcessPortImpl(new ProcessLogFactory(clock()), processRepository,
            domainEventPublisher, mock(CurrentUserServicePort.class), clock());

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
    void shouldPublishProcessChangedWithRecordedCommunication() {
        final ProcessLog processLog = processLog();
        when(processRepository.findByIdForUpdate(processLog.processId())).thenReturn(Optional.of(processLog));

        port.recordShipmentRejection(new RecordShipmentRejectionCommand(processLog.processId(),
                shipmentRejected("request", "response", null)));

        verify(processRepository).save(processLog);
        final ArgumentCaptor<DomainEvent> event = ArgumentCaptor.forClass(DomainEvent.class);
        verify(domainEventPublisher).publish(event.capture());
        assertThat(event.getValue()).isInstanceOfSatisfying(ProcessChanged.class,
                changed -> assertThat(changed.getSnapshot().communicationLogs()).hasSize(1));
    }

    @Test
    void shouldSkipChangeOfUnknownProcess() {
        when(processRepository.findByIdForUpdate(any())).thenReturn(Optional.empty());

        port.finish(new FinishProcessCommand(randomProcessId(), ProcessStatus.FAILURE, "fault"));

        verify(processRepository, never()).save(any());
        verify(domainEventPublisher, never()).publish(any());
    }
}
