package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.enumeration.HandoverPlace;

public record DeliveryHandoverReceiptDto(HandoverPlace handoverPlace, String receivedBy, String note) {
}
