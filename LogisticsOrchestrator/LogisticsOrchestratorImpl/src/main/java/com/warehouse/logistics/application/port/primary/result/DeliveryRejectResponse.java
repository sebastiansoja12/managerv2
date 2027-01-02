package com.warehouse.logistics.application.port.primary.result;

import java.util.List;

public record DeliveryRejectResponse(List<ShipmentRejectDetail> details) {

    public boolean allSucceeded() {
        return details.stream().allMatch(ShipmentRejectDetail::success);
    }

    public String failureDescription() {
        if (allSucceeded()) {
            return null;
        }
        return details.stream()
                .filter(detail -> !detail.success())
                .map(ShipmentRejectDetail::errorMessage)
                .filter(message -> message != null && !message.isBlank())
                .findFirst()
                .orElse("Reject failed for at least one shipment");
    }
}
