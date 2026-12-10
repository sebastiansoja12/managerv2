package com.warehouse.process.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.exception.ProcessLogModificationException;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessCommunication;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ProcessLogState;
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

    public void recordShipmentUpdate(final ShipmentUpdated shipmentUpdated, final Instant now) {
        openCommunicationLog(shipmentUpdated.processType(), shipmentUpdated.serviceType(), now)
                .recordShipmentUpdate(shipmentUpdated, now);
    }

    public void recordShipmentRejection(final ShipmentRejected shipmentRejected, final Instant now) {
        openCommunicationLog(shipmentRejected.processType(), shipmentRejected.serviceType(), now)
                .recordExchange(shipmentRejected.serviceType().name(), SHIPMENT_REJECTION, shipmentRejected.request(),
                        shipmentRejected.response(), shipmentRejected.faultDescription(), now);
    }

    public void recordDeviceValidation(final DeviceValidation deviceValidation,
                                       final UserId validatedBy,
                                       final Instant now) {
        openCommunicationLog(deviceValidation.processType(), deviceValidation.sourceServiceType(), now)
                .recordDeviceValidation(deviceValidation, validatedBy, now);
    }

    public void recordCommunication(final ProcessCommunication communication, final Instant now) {
        openCommunicationLog(communication.processType(), communication.sourceServiceType(), now)
                .recordExchange(communication.sourceServiceType().name(), communication.targetServiceType().name(),
                        communication.request(), communication.response(), communication.faultDescription(), now);
    }

    public ProcessId processId() {
        return processId;
    }

    public ProcessLogState state() {
        return new ProcessLogState(processId, request, response, status, faultDescription, deviceInformation,
                createdAt, modifiedAt, communicationLogStates(), version);
    }

    public ProcessLogSnapshot snapshot() {
        return new ProcessLogSnapshot(processId, request, response, status, faultDescription, deviceInformation,
                createdAt, modifiedAt, communicationLogStates());
    }

    private boolean isFinished() {
        return status == ProcessStatus.SUCCESS || status == ProcessStatus.FAILURE;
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
