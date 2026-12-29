package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.HandoverPlace;

public record HandoverReceiptApiDto(HandoverPlace handoverPlace,
                                    String receivedBy,
                                    String note) {
}
