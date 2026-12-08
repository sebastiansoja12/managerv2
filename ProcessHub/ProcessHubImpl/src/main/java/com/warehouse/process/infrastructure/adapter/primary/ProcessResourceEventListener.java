package com.warehouse.process.infrastructure.adapter.primary;

import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.command.ChangeProcessResponseCommand;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.RecordCommunicationCommand;
import com.warehouse.process.application.port.primary.command.RecordDeviceValidationCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentRejectionCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentUpdateCommand;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessCommunication;
import com.warehouse.process.domain.vo.ShipmentRejected;
import com.warehouse.process.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.process.infrastructure.event.ProcessCommunicationEvent;
import com.warehouse.process.infrastructure.event.ProcessDeviceValidatedEvent;
import com.warehouse.process.infrastructure.event.ProcessFinishEvent;
import com.warehouse.process.infrastructure.event.ProcessLogEvent;
import com.warehouse.process.infrastructure.event.ProcessResponseChangedEvent;
import com.warehouse.process.infrastructure.event.ProcessShipmentRejectedEvent;
import com.warehouse.process.infrastructure.event.ProcessShipmentRejectedFailedEvent;
import com.warehouse.process.infrastructure.event.ProcessShipmentUpdatedEvent;

@Component
public class ProcessResourceEventListener {

    private static final Logger log = LoggerFactory.getLogger(ProcessResourceEventListener.class);

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss.SSSS");

    private final ProcessPort processPort;

    private final CurrentOperatorService currentOperatorService;

    public ProcessResourceEventListener(final ProcessPort processPort, final CurrentOperatorService currentOperatorService) {
        this.processPort = processPort;
        this.currentOperatorService = currentOperatorService;
    }

    @EventListener
    public void handle(final ProcessFinishEvent event) {
        logEvent(event);
        this.processPort.finish(new FinishProcessCommand(event.getProcessLogId(),
                RequestMapper.map(event.getProcessStatus()), event.getFaultDescription()));
    }

    @EventListener
    public void handle(final ProcessShipmentUpdatedEvent event) {
        logEvent(event);
        this.processPort.recordShipmentUpdate(new RecordShipmentUpdateCommand(event.getProcessLogId(),
                RequestMapper.map(event.getShipmentUpdate(), this.currentOperatorService.getCurrentOperatorId())));
    }

    @EventListener
    public void handle(final ProcessShipmentRejectedEvent event) {
        if (event instanceof ProcessShipmentRejectedFailedEvent) {
            return;
        }
        logEvent(event);
        this.processPort.recordShipmentRejection(new RecordShipmentRejectionCommand(
                event.getProcessLogId(),
                new ShipmentRejected(event.getServiceType(), ProcessType.REJECT, event.getRequest(),
                        event.getResponse(), null)));
    }

    @EventListener
    public void handle(final ProcessShipmentRejectedFailedEvent event) {
        logEvent(event);
        final ProcessId processId = event.getProcessLogId();
        this.processPort.recordShipmentRejection(new RecordShipmentRejectionCommand(processId,
                new ShipmentRejected(event.getServiceType(), ProcessType.REJECT, event.getRequest(),
                        event.getResponse(), event.getFaultDescription())));
        this.processPort.finish(new FinishProcessCommand(processId, ProcessStatus.FAILURE, event.getFaultDescription()));
    }

    @EventListener
    public void handle(final ProcessDeviceValidatedEvent event) {
        logEvent(event);
        this.processPort.recordDeviceValidation(new RecordDeviceValidationCommand(event.getProcessId(),
                new DeviceValidation(event.getDeviceId(), event.getProcessType(), event.getSourceServiceType(),
                        event.getTargetServiceType(), event.getRequest(), event.getResponse(),
                        event.getFaultDescription())));
    }

    @EventListener
    public void handle(final ProcessResponseChangedEvent event) {
        logEvent(event);
        this.processPort.changeResponse(new ChangeProcessResponseCommand(event.getProcessLogId(),
                event.getResponse()));
    }

    @EventListener
    public void handle(final ProcessCommunicationEvent event) {
        logEvent(event);
        this.processPort.recordCommunication(new RecordCommunicationCommand(event.getProcessLogId(),
                new ProcessCommunication(event.getServiceType(), event.getTargetServiceType(), event.getProcessType(),
                        event.getRequest(), event.getResponse(), event.getFaultDescription())));
    }

    private void logEvent(final ProcessLogEvent event) {
        log.info("Detected event {} at {}", event.getClass().getSimpleName(),
                event.getCreatedAt().format(FORMATTER));
    }
}
