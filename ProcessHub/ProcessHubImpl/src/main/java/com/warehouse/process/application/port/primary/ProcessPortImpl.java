package com.warehouse.process.application.port.primary;

import java.time.Clock;
import java.time.Instant;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.process.application.port.primary.command.ChangeProcessResponseCommand;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RecordCommunicationCommand;
import com.warehouse.process.application.port.primary.command.RecordDeviceValidationCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentRejectionCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentUpdateCommand;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.domain.event.ProcessChanged;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.model.ProcessLogFactory;

@Transactional(propagation = Propagation.REQUIRES_NEW)
public class ProcessPortImpl implements ProcessPort {

    private final ProcessLogFactory processLogFactory;
    private final ProcessRepository processRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final CurrentUserServicePort currentUserServicePort;
    private final Clock clock;

    public ProcessPortImpl(final ProcessLogFactory processLogFactory,
                           final ProcessRepository processRepository,
                           final DomainEventPublisher domainEventPublisher,
                           final CurrentUserServicePort currentUserServicePort,
                           final Clock clock) {
        this.processLogFactory = processLogFactory;
        this.processRepository = processRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.currentUserServicePort = currentUserServicePort;
        this.clock = clock;
    }

    @Override
    public ProcessId initialize(final InitializeProcessCommand command) {
        final ProcessLog processLog = this.processLogFactory.initialize(command.request(), command.deviceInformation());
        this.processRepository.save(processLog);
        this.domainEventPublisher.publish(new ProcessCreated(processLog.snapshot(), Instant.now(this.clock)));
        return processLog.processId();
    }

    @Override
    public void changeResponse(final ChangeProcessResponseCommand command) {
        this.processRepository.findByIdForUpdate(command.processId()).ifPresent(processLog -> {
            final Instant now = Instant.now(this.clock);
            processLog.changeResponse(command.response(), now);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(new ProcessChanged(processLog.snapshot(), now));
        });
    }

    @Override
    public void finish(final FinishProcessCommand command) {
        this.processRepository.findByIdForUpdate(command.processId()).ifPresent(processLog -> {
            final Instant now = Instant.now(this.clock);
            processLog.finish(command.outcome(), command.faultDescription(), now);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(new ProcessFinished(processLog.snapshot(), now));
        });
    }

    @Override
    public void recordShipmentUpdate(final RecordShipmentUpdateCommand command) {
        this.processRepository.findByIdForUpdate(command.processId()).ifPresent(processLog -> {
            final Instant now = Instant.now(this.clock);
            processLog.recordShipmentUpdate(command.shipmentUpdated(), now);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(new ProcessChanged(processLog.snapshot(), now));
        });
    }

    @Override
    public void recordShipmentRejection(final RecordShipmentRejectionCommand command) {
        this.processRepository.findByIdForUpdate(command.processId()).ifPresent(processLog -> {
            final Instant now = Instant.now(this.clock);
            processLog.recordShipmentRejection(command.shipmentRejected(), now);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(new ProcessChanged(processLog.snapshot(), now));
        });
    }

    @Override
    public void recordDeviceValidation(final RecordDeviceValidationCommand command) {
        this.processRepository.findByIdForUpdate(command.processId()).ifPresent(processLog -> {
            final Instant now = Instant.now(this.clock);
            processLog.recordDeviceValidation(command.deviceValidation(),
                    this.currentUserServicePort.getCurrentUserId(), now);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(new ProcessChanged(processLog.snapshot(), now));
        });
    }

    @Override
    public void recordCommunication(final RecordCommunicationCommand command) {
        this.processRepository.findByIdForUpdate(command.processId()).ifPresent(processLog -> {
            final Instant now = Instant.now(this.clock);
            processLog.recordCommunication(command.communication(), now);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(new ProcessChanged(processLog.snapshot(), now));
        });
    }
}
