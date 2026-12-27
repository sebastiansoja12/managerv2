package com.warehouse.logistics.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;

import java.util.List;

public record ShipmentAcceptRequest(ProcessId processId,
                                    SupplierCode deliveringSupplierCode,
                                    List<TrackingNumber> trackingNumbers) {
}
