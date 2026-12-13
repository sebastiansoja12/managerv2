package com.warehouse.logistics.application.port.primary.result;

import java.util.List;



public record ShipmentReturnResult(List<ShipmentReturnDetail> details) {

    public boolean allSucceeded() {
        return details.stream().allMatch(ShipmentReturnDetail::success);
    }

    public String failureDescription() {
        if (allSucceeded()) {
            return null;
        }
        return details.stream()
                .filter(detail -> !detail.success())
                .map(ShipmentReturnDetail::errorMessage)
                .filter(message -> message != null && !message.isBlank())
                .findFirst()
                .orElse("Return failed for at least one shipment");
    }

}
