package com.warehouse.process.api.event.snapshot;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.ProcessId;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProcessReadModelData(ProcessId processId,
                                   String request,
                                   String response,
                                   ProcessStatus status,
                                   String faultDescription,
                                   ProcessDeviceReadModelData deviceInformation,
                                   Instant createdAt,
                                   Instant modifiedAt,
                                   List<CommunicationLogReadModelData> communicationLogs) {

    public ProcessReadModelData {
        communicationLogs = communicationLogs == null ? List.of() : List.copyOf(communicationLogs);
    }
}
