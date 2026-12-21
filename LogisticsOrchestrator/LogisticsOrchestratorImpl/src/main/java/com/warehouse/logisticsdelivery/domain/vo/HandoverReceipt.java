package com.warehouse.logisticsdelivery.domain.vo;

import com.warehouse.commonassets.enumeration.HandoverPlace;

public record HandoverReceipt(HandoverPlace handoverPlace, String receivedBy, String note) {
}
