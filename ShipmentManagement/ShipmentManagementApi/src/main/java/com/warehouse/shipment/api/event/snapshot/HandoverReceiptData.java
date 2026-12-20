package com.warehouse.shipment.api.event.snapshot;

import com.warehouse.commonassets.enumeration.HandoverPlace;

public record HandoverReceiptData(HandoverPlace handoverPlace, String receivedBy, String note) {
}
