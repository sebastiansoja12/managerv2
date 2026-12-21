package com.warehouse.logistics.application.port.primary.command;

import java.util.List;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.domain.vo.HandoverShipment;

public record ShipmentHandoverRequest(ProcessId processId,
                                      List<HandoverShipment> shipments,
                                      String recipientName,
                                      String signature,
                                      boolean registeredOffline,
                                      HandoverPlace handoverPlace,
                                      String handoverNote) {
}
