package com.warehouse.process.application.port.primary;

import java.time.Clock;
import java.time.Instant;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.application.port.primary.command.ChangeProcessResponseCommand;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RegisterDeviceValidationCommand;
import com.warehouse.process.application.port.primary.command.RegisterServiceExchangeCommand;
import com.warehouse.process.application.port.primary.command.RegisterShipmentUpdateCommand;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.service.InFlightProcessService;
import com.warehouse.process.domain.event.ProcessDeliveryCollected;
import com.warehouse.process.domain.event.ProcessDeliveryCompleted;
import com.warehouse.process.domain.event.ProcessDeliveryMissed;
import com.warehouse.process.domain.event.ProcessDeliveryRejected;
import com.warehouse.process.domain.event.ProcessDeliveryReturned;
import com.warehouse.process.domain.event.ProcessDeviceValidated;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessHandoverTokenVerified;
import com.warehouse.process.domain.event.ProcessPalletScanned;
import com.warehouse.process.domain.event.ProcessPalletUnloaded;
import com.warehouse.process.domain.event.ProcessResponseChanged;
import com.warehouse.process.domain.event.ProcessReturnTokenRedeemed;
import com.warehouse.process.domain.event.ProcessReturnTokenValidated;
import com.warehouse.process.domain.event.ProcessShipmentAccepted;
import com.warehouse.process.domain.event.ProcessShipmentCollected;
import com.warehouse.process.domain.event.ProcessShipmentHandedOver;
import com.warehouse.process.domain.event.ProcessShipmentHandoverRejected;
import com.warehouse.process.domain.event.ProcessShipmentRejected;
import com.warehouse.process.domain.event.ProcessShipmentReturned;
import com.warehouse.process.domain.event.ProcessShipmentSentOutForDelivery;
import com.warehouse.process.domain.event.ProcessShipmentUpdated;
import com.warehouse.process.domain.event.ProcessSupplierAssigned;
import com.warehouse.process.domain.event.ProcessTenantConfigurationRetrieved;
import com.warehouse.process.domain.event.ProcessShipmentIdentified;
import com.warehouse.process.domain.event.ProcessDeliveryAttemptNotified;
import com.warehouse.process.domain.event.ProcessDeliveryInstructionRetrieved;
import com.warehouse.process.domain.event.ProcessSupplierConfigurationRetrieved;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.model.ProcessLogFactory;

public class ProcessPortImpl implements ProcessPort {

    private final ProcessLogFactory processLogFactory;
    private final InFlightProcessService inFlightProcessService;
    private final CurrentUserServicePort currentUserServicePort;
    private final Clock clock;

    public ProcessPortImpl(final ProcessLogFactory processLogFactory,
                           final InFlightProcessService inFlightProcessService,
                           final CurrentUserServicePort currentUserServicePort,
                           final Clock clock) {
        this.processLogFactory = processLogFactory;
        this.inFlightProcessService = inFlightProcessService;
        this.currentUserServicePort = currentUserServicePort;
        this.clock = clock;
    }

    @Override
    public ProcessId initialize(final InitializeProcessCommand command) {
        final ProcessLog processLog = this.processLogFactory.initialize(command.request(), command.deviceInformation());
        this.inFlightProcessService.open(processLog);
        return processLog.processId();
    }

    @Override
    public void changeResponse(final ChangeProcessResponseCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.changeResponse(command.response(), now),
                processLog -> new ProcessResponseChanged(processLog.snapshot(), command.response(), now));
    }

    @Override
    public void finish(final FinishProcessCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.finish(command.processId(),
                processLog -> processLog.finish(command.outcome(), command.faultDescription(), now),
                processLog -> new ProcessFinished(processLog.snapshot(), now));
    }

    @Override
    public void registerShipmentUpdate(final RegisterShipmentUpdateCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentUpdate(command.shipmentUpdated(), now),
                processLog -> new ProcessShipmentUpdated(processLog.snapshot(), command.shipmentUpdated(), now));
    }

    @Override
    public void registerShipmentRejection(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentRejection(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentRejected(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerShipmentReturn(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentReturn(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentReturned(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeviceValidation(final RegisterDeviceValidationCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeviceValidation(command.deviceValidation(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeviceValidated(processLog.snapshot(), command.deviceValidation(), now));
    }

    @Override
    public void registerPalletScan(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerPalletScan(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessPalletScanned(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerPalletUnload(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerPalletUnload(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessPalletUnloaded(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryReturn(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryReturn(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryReturned(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryRejection(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryRejection(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryRejected(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryMiss(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryMiss(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryMissed(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryCollect(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryCollect(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryCollected(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryCompletion(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryCompletion(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryCompleted(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerSupplierAssignment(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerSupplierAssignment(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessSupplierAssigned(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerSupplierConfiguration(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerSupplierConfiguration(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessSupplierConfigurationRetrieved(processLog.snapshot(), command.exchange(),
                        now));
    }

    @Override
    public void registerTenantConfiguration(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerTenantConfiguration(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessTenantConfigurationRetrieved(processLog.snapshot(), command.exchange(),
                        now));
    }

    @Override
    public void registerShipmentIdentification(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentIdentification(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentIdentified(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryAttemptNotification(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryAttemptNotification(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryAttemptNotified(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerDeliveryInstruction(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerDeliveryInstruction(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessDeliveryInstructionRetrieved(processLog.snapshot(), command.exchange(),
                        now));
    }

    @Override
    public void registerShipmentAcceptance(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentAcceptance(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentAccepted(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerShipmentOutForDelivery(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentOutForDelivery(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentSentOutForDelivery(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerShipmentCollect(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentCollect(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentCollected(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerShipmentHandover(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentHandover(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentHandedOver(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerShipmentHandoverRejection(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerShipmentHandoverRejection(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessShipmentHandoverRejected(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerHandoverTokenVerification(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerHandoverTokenVerification(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessHandoverTokenVerified(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerReturnTokenValidation(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerReturnTokenValidation(command.exchange(),
                        this.currentUserServicePort.getCurrentUserId(), now),
                processLog -> new ProcessReturnTokenValidated(processLog.snapshot(), command.exchange(), now));
    }

    @Override
    public void registerReturnTokenRedemption(final RegisterServiceExchangeCommand command) {
        final Instant now = Instant.now(this.clock);
        this.inFlightProcessService.change(command.processId(),
                processLog -> processLog.registerReturnTokenRedemption(command.exchange(), now),
                processLog -> new ProcessReturnTokenRedeemed(processLog.snapshot(), command.exchange(), now));
    }
}
