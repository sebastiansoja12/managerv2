package com.warehouse.shipment.infrastructure.dto;

import com.warehouse.commonassets.enumeration.HandoverPlace;

public record HandoverReceiptDto(HandoverPlace handoverPlace, String receivedBy, String note) {
}
