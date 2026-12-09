package com.warehouse.logistics.application.port.primary.command;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.terminal.DeviceInformation;

public record ShipmentRejectCommand(ProcessId processId, DeviceInformation deviceInformation,
                                    List<ShipmentRejectItem> items) {
}
