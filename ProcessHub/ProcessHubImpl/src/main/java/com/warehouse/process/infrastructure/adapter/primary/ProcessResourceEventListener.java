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
import com.warehouse.process.application.port.primary.command.RegisterDeviceValidationCommand;
import com.warehouse.process.application.port.primary.command.RegisterShipmentRejectionCommand;
import com.warehouse.process.application.port.primary.command.RegisterShipmentUpdateCommand;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ShipmentRejected;
import com.warehouse.process.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.process.infrastructure.event.DeliveryCollectCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryCompletionCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryMissedCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryRejectCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryReturnCommunicationEvent;
import com.warehouse.process.infrastructure.event.HandoverTokenVerificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.PalletScanCommunicationEvent;
import com.warehouse.process.infrastructure.event.PalletUnloadCommunicationEvent;
import com.warehouse.process.infrastructure.event.ProcessDeviceValidatedEvent;
import com.warehouse.process.infrastructure.event.ProcessFinishEvent;
import com.warehouse.process.infrastructure.event.ProcessLogEvent;
import com.warehouse.process.infrastructure.event.ProcessResponseChangedEvent;
import com.warehouse.process.infrastructure.event.ProcessShipmentRejectedEvent;
import com.warehouse.process.infrastructure.event.ProcessShipmentRejectedFailedEvent;
import com.warehouse.process.infrastructure.event.ProcessShipmentUpdatedEvent;
import com.warehouse.process.infrastructure.event.ReturnTokenRedemptionCommunicationEvent;
import com.warehouse.process.infrastructure.event.ReturnTokenValidationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentAcceptanceCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentCollectCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentHandoverCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentOutForDeliveryCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentReturnCommunicationEvent;
import com.warehouse.process.infrastructure.event.SupplierAssignmentCommunicationEvent;
import com.warehouse.process.infrastructure.event.OperatorConfigurationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentIdentificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryInstructionCommunicationEvent;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;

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
        this.processPort.registerShipmentUpdate(new RegisterShipmentUpdateCommand(event.getProcessLogId(),
                RequestMapper.map(event.getShipmentUpdate(), this.currentOperatorService.getCurrentOperatorId())));
    }

    @EventListener
    public void handle(final ProcessShipmentRejectedEvent event) {
        if (event instanceof ProcessShipmentRejectedFailedEvent) {
            return;
        }
        logEvent(event);
        this.processPort.registerShipmentRejection(new RegisterShipmentRejectionCommand(
                event.getProcessLogId(),
                new ShipmentRejected(event.getServiceType(), ProcessType.REJECT, event.getRequest(),
                        event.getResponse(), null)));
    }

    @EventListener
    public void handle(final ProcessShipmentRejectedFailedEvent event) {
        logEvent(event);
        final ProcessId processId = event.getProcessLogId();
        this.processPort.registerShipmentRejection(new RegisterShipmentRejectionCommand(processId,
                new ShipmentRejected(event.getServiceType(), ProcessType.REJECT, event.getRequest(),
                        event.getResponse(), event.getFaultDescription())));
        this.processPort.finish(new FinishProcessCommand(processId, ProcessStatus.FAILURE, event.getFaultDescription()));
    }

    @EventListener
    public void handle(final ProcessDeviceValidatedEvent event) {
        logEvent(event);
        this.processPort.registerDeviceValidation(new RegisterDeviceValidationCommand(event.getProcessId(),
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
    public void handle(final PalletScanCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerPalletScan(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final PalletUnloadCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerPalletUnload(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final DeliveryReturnCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerDeliveryReturn(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final DeliveryRejectCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerDeliveryRejection(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final DeliveryMissedCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerDeliveryMiss(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final DeliveryCollectCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerDeliveryCollect(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final DeliveryCompletionCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerDeliveryCompletion(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final SupplierAssignmentCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerSupplierAssignment(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final SupplierConfigurationCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerSupplierConfiguration(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final OperatorConfigurationCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerOperatorConfiguration(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ShipmentIdentificationCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerShipmentIdentification(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final DeliveryInstructionCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerDeliveryInstruction(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ShipmentAcceptanceCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerShipmentAcceptance(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ShipmentOutForDeliveryCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerShipmentOutForDelivery(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ShipmentCollectCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerShipmentCollect(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ShipmentHandoverCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerShipmentHandover(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final HandoverTokenVerificationCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerHandoverTokenVerification(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ReturnTokenValidationCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerReturnTokenValidation(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ReturnTokenRedemptionCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerReturnTokenRedemption(RequestMapper.map(event));
    }

    @EventListener
    public void handle(final ShipmentReturnCommunicationEvent event) {
        logEvent(event);
        this.processPort.registerShipmentReturn(RequestMapper.map(event));
    }

    private void logEvent(final ProcessLogEvent event) {
        log.info("Detected event {} at {}", event.getClass().getSimpleName(),
                event.getCreatedAt().format(FORMATTER));
    }
}
