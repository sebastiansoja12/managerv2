package com.warehouse.logistics.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.terminal.DeviceInformation;

import java.util.List;

public record DeliveryRejectRequest(ProcessId processId, DeviceInformation deviceInformation,
                                    List<ShipmentRejectItem> items) {
}
