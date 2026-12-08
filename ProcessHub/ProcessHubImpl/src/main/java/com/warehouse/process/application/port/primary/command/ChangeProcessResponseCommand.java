package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;

public record ChangeProcessResponseCommand(ProcessId processId, String response) {
}
