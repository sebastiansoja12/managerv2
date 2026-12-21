package com.warehouse.deliveryhandover.api.dto;

import java.util.List;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.ProcessId;

public record DeliveryHandoverRequestDto(ProcessId processId,
                                         List<DeliveryHandoverShipmentDto> shipments,
                                         String recipientName,
                                         String signature,
                                         boolean registeredOffline,
                                         HandoverPlace handoverPlace,
                                         String handoverNote) {
}
