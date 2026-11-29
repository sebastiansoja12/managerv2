package com.warehouse.process.domain.port.primary;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.enumeration.ProcessStatus;
import com.warehouse.process.domain.model.InitializeProcessCommand;
import com.warehouse.process.domain.model.ProcessDeviceValidatedCommand;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.service.ProcessService;
import com.warehouse.process.domain.vo.ChangeResponseProcessCommand;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessCommunication;
import com.warehouse.process.domain.vo.ShipmentRejected;
import com.warehouse.process.domain.vo.ShipmentUpdated;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProcessPortImpl implements ProcessPort {

    private static final Logger log = LoggerFactory.getLogger(ProcessPortImpl.class);

    private final ProcessService processService;

    public ProcessPortImpl(final ProcessService processService) {
        this.processService = processService;
    }

    @Override
    public ProcessId initialize(final InitializeProcessCommand command) {
        final ProcessId processId = this.processService.nextProcessId();
        final ProcessLog processLog = ProcessLog.builder()
                .processId(processId)
                .createdAt(Instant.now())
                .modifiedAt(Instant.now())
                .deviceInformation(command.deviceInformation())
                .request(command.request())
                .build();
        this.processService.createProcess(processLog);
        return processId;
    }

    @Override
    public void changeResponse(final ChangeResponseProcessCommand command) {
        this.processService.updateResponse(command.processId(), command.response());
    }

    @Override
    public void finishProcess(final ProcessId processId, final ProcessStatus processStatus) {
        finishProcess(processId, processStatus, null);
    }

    @Override
    public void finishProcess(final ProcessId processId, final ProcessStatus processStatus, final String faultDescription) {
        if (processStatus.equals(ProcessStatus.SUCCESS)) {
            this.processService.logFinishedProcess(processId);
        } else if (processStatus.equals(ProcessStatus.FAILURE)) {
            this.processService.logFailedProcess(processId, faultDescription);
        }
    }

    @Override
    public void assignShipmentUpdated(final ProcessId processId, final ShipmentUpdated shipmentUpdated) {
        this.processService.assignShipmentUpdated(processId, shipmentUpdated);
    }

    @Override
    public void assignShipmentRejected(final ProcessId processId, final ShipmentRejected shipmentRejected) {
        this.processService.assignShipmentRejected(processId, shipmentRejected);
    }

    @Override
    public void assignProcessDeviceValidation(final ProcessDeviceValidatedCommand command) {
        this.processService.assignDeviceValidation(command.getProcessId(), DeviceValidation.of(command));
    }

    @Override
    public void assignCommunication(final ProcessId processId, final ProcessCommunication communication) {
        this.processService.assignCommunication(processId, communication);
    }

    @Override
    public ProcessLog findByIdForCurrentDepartment(final ProcessId processId) {
        return this.processService.findByIdForCurrentDepartment(processId);
    }

    @Override
    public Page<ProcessLog> findAllForCurrentDepartment(final Pageable pageable) {
        return this.processService.findAllForCurrentDepartment(pageable);
    }
}
