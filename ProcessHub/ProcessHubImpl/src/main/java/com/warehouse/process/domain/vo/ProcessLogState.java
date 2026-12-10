package com.warehouse.process.domain.vo;

import java.time.Instant;
import java.util.List;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.model.DeviceInformation;

public record ProcessLogState(ProcessId processId,
                              String request,
                              String response,
                              ProcessStatus status,
                              String faultDescription,
                              DeviceInformation deviceInformation,
                              Instant createdAt,
                              Instant modifiedAt,
                              List<CommunicationLogState> communicationLogs,
                              Long version) {

    public ProcessLogState {
        communicationLogs = communicationLogs == null ? List.of() : List.copyOf(communicationLogs);
    }
}
