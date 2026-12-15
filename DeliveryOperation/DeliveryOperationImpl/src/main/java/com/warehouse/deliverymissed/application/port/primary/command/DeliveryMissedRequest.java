package com.warehouse.deliverymissed.application.port.primary.command;

import java.util.Set;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.terminal.DeviceInformation;

public record DeliveryMissedRequest(ProcessId processId, DeliveryId deliveryId, Set<TrackingNumber> trackingNumbers,
                                    DeviceInformation deviceInformation) {
}
