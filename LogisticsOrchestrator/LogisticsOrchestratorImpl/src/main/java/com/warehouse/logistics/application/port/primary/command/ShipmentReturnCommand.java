package com.warehouse.logistics.application.port.primary.command;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.terminal.DeviceInformation;

public record ShipmentReturnCommand(ProcessId processId, DeviceInformation deviceInformation,
                                    List<ShipmentReturnItem> items) {
}
