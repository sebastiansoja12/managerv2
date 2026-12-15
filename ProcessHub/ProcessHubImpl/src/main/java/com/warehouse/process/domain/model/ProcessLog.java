package com.warehouse.process.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.CommunicationLogId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.exception.ProcessLogModificationException;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ProcessLogState;
import com.warehouse.process.domain.vo.ServiceExchange;
import com.warehouse.process.domain.vo.ShipmentRejected;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public class ProcessLog {

    private static final String SHIPMENT_REJECTION = "SHIPMENT_REJECTION";

    private final ProcessId processId;
    private final String request;
    private final DeviceInformation deviceInformation;
    private final Instant createdAt;
    private final Long version;
    private final List<CommunicationLogDetail> communicationLogs;
    private String response;
    private ProcessStatus status;
    private String faultDescription;
    private Instant modifiedAt;

    private ProcessLog(final ProcessLogState state) {
        this.processId = state.processId();
        this.request = state.request();
        this.response = state.response();
        this.status = state.status();
        this.faultDescription = state.faultDescription();
        this.deviceInformation = state.deviceInformation();
        this.createdAt = state.createdAt();
        this.modifiedAt = state.modifiedAt();
        this.version = state.version();
        this.communicationLogs = new ArrayList<>(state.communicationLogs().stream()
                .map(CommunicationLogDetail::rehydrate)
                .toList());
    }

    static ProcessLog initialize(final ProcessId processId,
                                 final String request,
                                 final DeviceInformation deviceInformation,
                                 final Instant now) {
        return new ProcessLog(new ProcessLogState(processId, request, null, null, null, deviceInformation, now, now,
                List.of(), null));
    }

    public static ProcessLog rehydrate(final ProcessLogState state) {
        return new ProcessLog(state);
    }

    public void changeResponse(final String response, final Instant now) {
        this.response = response;
        this.modifiedAt = now;
    }

    public void finish(final ProcessStatus outcome, final String faultDescription, final Instant now) {
        if (isFinished()) {
            return;
        }
        if (outcome != ProcessStatus.SUCCESS && outcome != ProcessStatus.FAILURE) {
            throw new ProcessLogModificationException("Process can only finish with SUCCESS or FAILURE, got " + outcome);
        }
        this.status = outcome;
        this.faultDescription = faultDescription;
        this.modifiedAt = now;
    }

    public void registerShipmentUpdate(final ShipmentUpdated shipmentUpdated, final Instant now) {
        openCommunicationLog(shipmentUpdated.processType(), shipmentUpdated.serviceType(), now)
                .registerShipmentUpdate(shipmentUpdated, now);
    }

    public void registerShipmentRejection(final ShipmentRejected shipmentRejected,
                                          final UserId rejectedBy,
                                          final Instant now) {
        openCommunicationLog(shipmentRejected.processType(), shipmentRejected.serviceType(), now)
                .registerExchange(shipmentRejected.serviceType().name(), SHIPMENT_REJECTION, rejectedBy,
                        shipmentRejected.request(), shipmentRejected.response(), shipmentRejected.faultDescription(),
                        now);
    }

    public void registerShipmentReturn(final ServiceExchange exchange,
                                       final UserId returnedBy,
                                       final Instant now) {
        registerExchange(exchange, returnedBy, now);
    }

    public void registerDeviceValidation(final DeviceValidation deviceValidation,
                                       final UserId validatedBy,
                                       final Instant now) {
        openCommunicationLog(deviceValidation.processType(), deviceValidation.sourceServiceType(), now)
                .registerDeviceValidation(deviceValidation, validatedBy, now);
    }

    public void registerPalletScan(final ServiceExchange exchange,
                                   final UserId scannedBy,
                                   final Instant now) {
        registerExchange(exchange, scannedBy, now);
    }

    public void registerPalletUnload(final ServiceExchange exchange,
                                     final UserId unloadedBy,
                                     final Instant now) {
        registerExchange(exchange, unloadedBy, now);
    }

    public void registerDeliveryReturn(final ServiceExchange exchange,
                                       final UserId returnedBy,
                                       final Instant now) {
        registerExchange(exchange, returnedBy, now);
    }

    public void registerDeliveryRejection(final ServiceExchange exchange,
                                          final UserId rejectedBy,
                                          final Instant now) {
        registerExchange(exchange, rejectedBy, now);
    }

    public void registerDeliveryMiss(final ServiceExchange exchange,
                                     final UserId reportedBy,
                                     final Instant now) {
        registerExchange(exchange, reportedBy, now);
    }

    public void registerDeliveryCollect(final ServiceExchange exchange,
                                        final UserId collectedBy,
                                        final Instant now) {
        registerExchange(exchange, collectedBy, now);
    }

    public void registerDeliveryCompletion(final ServiceExchange exchange,
                                           final UserId completedBy,
                                           final Instant now) {
        registerExchange(exchange, completedBy, now);
    }

    public void registerSupplierAssignment(final ServiceExchange exchange,
                                           final UserId assignedBy,
                                           final Instant now) {
        registerExchange(exchange, assignedBy, now);
    }

    public void registerSupplierConfiguration(final ServiceExchange exchange,
                                              final UserId retrievedBy,
                                              final Instant now) {
        registerExchange(exchange, retrievedBy, now);
    }

    public void registerOperatorConfiguration(final ServiceExchange exchange,
                                              final UserId retrievedBy,
                                              final Instant now) {
        registerExchange(exchange, retrievedBy, now);
    }

    public void registerShipmentIdentification(final ServiceExchange exchange,
                                               final UserId identifiedBy,
                                               final Instant now) {
        registerExchange(exchange, identifiedBy, now);
    }

    public void registerDeliveryInstruction(final ServiceExchange exchange,
                                            final UserId retrievedBy,
                                            final Instant now) {
        registerExchange(exchange, retrievedBy, now);
    }

    public void registerShipmentAcceptance(final ServiceExchange exchange,
                                           final UserId acceptedBy,
                                           final Instant now) {
        registerExchange(exchange, acceptedBy, now);
    }

    public void registerShipmentOutForDelivery(final ServiceExchange exchange,
                                               final UserId sentOutBy,
                                               final Instant now) {
        registerExchange(exchange, sentOutBy, now);
    }

    public void registerShipmentCollect(final ServiceExchange exchange,
                                        final UserId collectedBy,
                                        final Instant now) {
        registerExchange(exchange, collectedBy, now);
    }

    public void registerShipmentHandover(final ServiceExchange exchange,
                                         final UserId handedOverBy,
                                         final Instant now) {
        registerExchange(exchange, handedOverBy, now);
    }

    public void registerHandoverTokenVerification(final ServiceExchange exchange,
                                                  final UserId verifiedBy,
                                                  final Instant now) {
        registerExchange(exchange, verifiedBy, now);
    }

    public void registerReturnTokenValidation(final ServiceExchange exchange,
                                              final UserId validatedBy,
                                              final Instant now) {
        registerExchange(exchange, validatedBy, now);
    }

    public void registerReturnTokenRedemption(final ServiceExchange exchange, final Instant now) {
        registerExchange(exchange, null, now);
    }

    public void mergeInFlightChanges(final ProcessLog inFlight) {
        inFlight.communicationLogStates().stream()
                .filter(state -> !hasCommunicationLog(state.communicationLogId()))
                .map(CommunicationLogDetail::rehydrate)
                .forEach(this.communicationLogs::add);
        if (inFlight.response != null) {
            this.response = inFlight.response;
        }
        if (inFlight.isFinished() && !isFinished()) {
            this.status = inFlight.status;
            this.faultDescription = inFlight.faultDescription;
        }
        if (inFlight.modifiedAt.isAfter(this.modifiedAt)) {
            this.modifiedAt = inFlight.modifiedAt;
        }
    }

    public ProcessId processId() {
        return processId;
    }

    public Instant modifiedAt() {
        return modifiedAt;
    }

    public boolean isFinished() {
        return status == ProcessStatus.SUCCESS || status == ProcessStatus.FAILURE;
    }

    public ProcessLogState state() {
        return new ProcessLogState(processId, request, response, status, faultDescription, deviceInformation,
                createdAt, modifiedAt, communicationLogStates(), version);
    }

    public ProcessLogSnapshot snapshot() {
        return new ProcessLogSnapshot(processId, request, response, status, faultDescription, deviceInformation,
                createdAt, modifiedAt, communicationLogStates());
    }

    private boolean hasCommunicationLog(final CommunicationLogId communicationLogId) {
        return communicationLogStates().stream()
                .anyMatch(state -> state.communicationLogId().equals(communicationLogId));
    }

    private void registerExchange(final ServiceExchange exchange, final UserId registeredBy, final Instant now) {
        openCommunicationLog(exchange.processType(), exchange.sourceServiceType(), now)
                .registerExchange(exchange, registeredBy, now);
    }

    private CommunicationLogDetail openCommunicationLog(final ProcessType processType,
                                                        final ServiceType serviceType,
                                                        final Instant now) {
        final CommunicationLogDetail communicationLog = CommunicationLogDetail.open(processType, serviceType, now);
        this.communicationLogs.add(communicationLog);
        this.modifiedAt = now;
        return communicationLog;
    }

    private List<CommunicationLogState> communicationLogStates() {
        return communicationLogs.stream().map(CommunicationLogDetail::state).toList();
    }
}
