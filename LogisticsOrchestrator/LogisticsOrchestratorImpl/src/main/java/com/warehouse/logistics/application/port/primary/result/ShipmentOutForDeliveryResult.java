package com.warehouse.logistics.application.port.primary.result;

import java.util.List;

public record ShipmentOutForDeliveryResult(List<ShipmentOutForDeliveryDetail> details) {

    public boolean allSentOut() {
        return details.stream().allMatch(ShipmentOutForDeliveryDetail::sentOut);
    }

    public String failureDescription() {
        if (allSentOut()) {
            return null;
        }
        return details.stream()
                .filter(detail -> !detail.sentOut())
                .map(ShipmentOutForDeliveryDetail::errorMessage)
                .filter(message -> message != null && !message.isBlank())
                .findFirst()
                .orElse("Out for delivery failed for at least one shipment");
    }
}
