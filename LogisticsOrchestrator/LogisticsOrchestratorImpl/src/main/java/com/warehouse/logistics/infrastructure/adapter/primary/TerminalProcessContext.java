package com.warehouse.logistics.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.terminal.DeviceInformation;

public record TerminalProcessContext(ProcessId processId, DeviceInformation deviceInformation) {
}
