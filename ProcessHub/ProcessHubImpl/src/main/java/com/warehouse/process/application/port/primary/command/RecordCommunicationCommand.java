package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.vo.ProcessCommunication;

public record RecordCommunicationCommand(ProcessId processId, ProcessCommunication communication) {
}
