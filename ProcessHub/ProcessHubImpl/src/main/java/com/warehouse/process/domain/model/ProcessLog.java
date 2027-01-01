package com.warehouse.process.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.warehouse.commonassets.enumeration.ExchangeType;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.CommunicationLogId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.enumeration.ProcessLogFailureReason;
import com.warehouse.process.domain.exception.ProcessLogModificationException;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ProcessLogState;
import com.warehouse.process.domain.vo.ServiceExchange;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public class ProcessLog {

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
            throw new ProcessLogModificationException(ProcessLogFailureReason.INVALID_FINISH_STATUS.message(outcome));
        }
        this.status = outcome;
        this.faultDescription = faultDescription;
        this.modifiedAt = now;
    }

    public void registerShipmentUpdate(final ShipmentUpdated shipmentUpdated, final Instant now) {
        addCommunicationLog(CommunicationLogDetail.register(ExchangeType.SHIPMENT_UPDATE, shipmentUpdated.exchange(),
                shipmentUpdated.createdBy(), shipmentUpdated.deviceId(), shipmentUpdated.departmentCode(), now), now);
    }

    public void registerShipmentRejection(final ServiceExchange exchange,
                                          final UserId rejectedBy,
                                          final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_REJECTION, exchange, rejectedBy, now);
    }

    public void registerShipmentReturn(final ServiceExchange exchange,
                                       final UserId returnedBy,
                                       final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_RETURN, exchange, returnedBy, now);
    }

    public void registerDeviceValidation(final DeviceValidation deviceValidation,
                                         final UserId validatedBy,
                                         final Instant now) {
        addCommunicationLog(CommunicationLogDetail.register(ExchangeType.DEVICE_VALIDATION, deviceValidation.exchange(),
                validatedBy, deviceValidation.deviceId(), null, now), now);
    }

    public void registerPalletScan(final ServiceExchange exchange,
                                   final UserId scannedBy,
                                   final Instant now) {
        registerExchange(ExchangeType.PALLET_SCAN, exchange, scannedBy, now);
    }

    public void registerPalletUnload(final ServiceExchange exchange,
                                     final UserId unloadedBy,
                                     final Instant now) {
        registerExchange(ExchangeType.PALLET_UNLOAD, exchange, unloadedBy, now);
    }

    public void registerDeliveryReturn(final ServiceExchange exchange,
                                       final UserId returnedBy,
                                       final Instant now) {
        registerExchange(ExchangeType.DELIVERY_RETURN, exchange, returnedBy, now);
    }

    public void registerDeliveryRejection(final ServiceExchange exchange,
                                          final UserId rejectedBy,
                                          final Instant now) {
        registerExchange(ExchangeType.DELIVERY_REJECTION, exchange, rejectedBy, now);
    }

    public void registerDeliveryMiss(final ServiceExchange exchange,
                                     final UserId reportedBy,
                                     final Instant now) {
        registerExchange(ExchangeType.DELIVERY_MISS, exchange, reportedBy, now);
    }

    public void registerDeliveryCollect(final ServiceExchange exchange,
                                        final UserId collectedBy,
                                        final Instant now) {
        registerExchange(ExchangeType.DELIVERY_COLLECT, exchange, collectedBy, now);
    }

    public void registerDeliveryCompletion(final ServiceExchange exchange,
                                           final UserId completedBy,
                                           final Instant now) {
        registerExchange(ExchangeType.DELIVERY_COMPLETION, exchange, completedBy, now);
    }

    public void registerSupplierAssignment(final ServiceExchange exchange,
                                           final UserId assignedBy,
                                           final Instant now) {
        registerExchange(ExchangeType.SUPPLIER_ASSIGNMENT, exchange, assignedBy, now);
    }

    public void registerSupplierConfiguration(final ServiceExchange exchange,
                                              final UserId retrievedBy,
                                              final Instant now) {
        registerExchange(ExchangeType.SUPPLIER_CONFIGURATION, exchange, retrievedBy, now);
    }

    public void registerTenantConfiguration(final ServiceExchange exchange,
                                              final UserId retrievedBy,
                                              final Instant now) {
        registerExchange(ExchangeType.TENANT_CONFIGURATION, exchange, retrievedBy, now);
    }

    public void registerShipmentIdentification(final ServiceExchange exchange,
                                               final UserId identifiedBy,
                                               final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_IDENTIFICATION, exchange, identifiedBy, now);
    }

    public void registerDeliveryInstruction(final ServiceExchange exchange,
                                            final UserId retrievedBy,
                                            final Instant now) {
        registerExchange(ExchangeType.DELIVERY_INSTRUCTION, exchange, retrievedBy, now);
    }

    public void registerDeliveryAttemptNotification(final ServiceExchange exchange,
                                                    final UserId notifiedBy,
                                                    final Instant now) {
        registerExchange(ExchangeType.DELIVERY_ATTEMPT_NOTIFICATION, exchange, notifiedBy, now);
    }

    public void registerShipmentAcceptance(final ServiceExchange exchange,
                                           final UserId acceptedBy,
                                           final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_ACCEPTANCE, exchange, acceptedBy, now);
    }

    public void registerShipmentOutForDelivery(final ServiceExchange exchange,
                                               final UserId sentOutBy,
                                               final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_OUT_FOR_DELIVERY, exchange, sentOutBy, now);
    }

    public void registerShipmentCollect(final ServiceExchange exchange,
                                        final UserId collectedBy,
                                        final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_COLLECT, exchange, collectedBy, now);
    }

    public void registerShipmentHandover(final ServiceExchange exchange,
                                         final UserId handedOverBy,
                                         final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_HANDOVER, exchange, handedOverBy, now);
    }

    public void registerShipmentHandoverRejection(final ServiceExchange exchange,
                                                  final UserId rejectedBy,
                                                  final Instant now) {
        registerExchange(ExchangeType.SHIPMENT_HANDOVER_REJECTION, exchange, rejectedBy, now);
    }

    public void registerHandoverTokenVerification(final ServiceExchange exchange,
                                                  final UserId verifiedBy,
                                                  final Instant now) {
        registerExchange(ExchangeType.HANDOVER_TOKEN_VERIFICATION, exchange, verifiedBy, now);
    }

    public void registerReturnTokenValidation(final ServiceExchange exchange,
                                              final UserId validatedBy,
                                              final Instant now) {
        registerExchange(ExchangeType.RETURN_TOKEN_VALIDATION, exchange, validatedBy, now);
    }

    public void registerReturnTokenRedemption(final ServiceExchange exchange, final Instant now) {
        registerExchange(ExchangeType.RETURN_TOKEN_REDEMPTION, exchange, null, now);
    }

    public void updateCommunicationLog(final CommunicationLogId communicationLogId,
                                       final ServiceExchange exchange,
                                       final UserId updatedBy,
                                       final Instant now) {
        final CommunicationLogDetail communicationLog = this.communicationLogs.stream()
                .filter(log -> log.communicationLogId().equals(communicationLogId))
                .findFirst()
                .orElseThrow(() -> new ProcessLogModificationException(
                        ProcessLogFailureReason.COMMUNICATION_LOG_NOT_FOUND.message(communicationLogId.value(),
                                processId.value())));
        communicationLog.update(exchange, updatedBy, now);
        this.modifiedAt = now;
    }

    public void mergeInFlightChanges(final ProcessLog inFlight) {
        inFlight.communicationLogStates().forEach(this::mergeCommunicationLog);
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

    private void mergeCommunicationLog(final CommunicationLogState inFlight) {
        for (int index = 0; index < this.communicationLogs.size(); index++) {
            final CommunicationLogDetail stored = this.communicationLogs.get(index);
            if (stored.communicationLogId().equals(inFlight.communicationLogId())) {
                if (stored.isOlderThan(inFlight)) {
                    this.communicationLogs.set(index, CommunicationLogDetail.rehydrate(inFlight));
                }
                return;
            }
        }
        this.communicationLogs.add(CommunicationLogDetail.rehydrate(inFlight));
    }

    private void registerExchange(final ExchangeType exchangeType,
                                  final ServiceExchange exchange,
                                  final UserId registeredBy,
                                  final Instant now) {
        addCommunicationLog(CommunicationLogDetail.register(exchangeType, exchange, registeredBy, null, null, now),
                now);
    }

    private void addCommunicationLog(final CommunicationLogDetail communicationLog, final Instant now) {
        this.communicationLogs.add(communicationLog);
        this.modifiedAt = now;
    }

    private List<CommunicationLogState> communicationLogStates() {
        return communicationLogs.stream().map(CommunicationLogDetail::state).toList();
    }
}
