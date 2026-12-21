package com.warehouse.deliveryhandover.application.port.primary.command;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;

import java.util.List;

public record DeliveryHandoverRequest(ProcessId processId,
                                      List<HandoverShipment> shipments,
                                      String recipientName,
                                      String signature,
                                      boolean registeredOffline,
                                      HandoverPlace handoverPlace,
                                      String handoverNote) {
}
