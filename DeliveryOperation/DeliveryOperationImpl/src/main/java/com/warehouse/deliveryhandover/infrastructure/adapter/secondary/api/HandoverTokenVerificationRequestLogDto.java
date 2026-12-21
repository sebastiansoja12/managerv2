package com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;

public record HandoverTokenVerificationRequestLogDto(ProcessId processId,
                                                     ShipmentId shipmentId,
                                                     boolean codeProvided,
                                                     boolean registeredOffline) {
}
