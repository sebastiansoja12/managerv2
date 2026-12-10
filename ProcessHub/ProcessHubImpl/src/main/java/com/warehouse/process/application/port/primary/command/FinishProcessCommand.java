package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.ProcessId;

public record FinishProcessCommand(ProcessId processId, ProcessStatus outcome, String faultDescription) {
}
