package com.warehouse.logistics.application.port.primary.result;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;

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

    public Set<LogisticsRequest> deliveryAttempts() {
        return details.stream()
                .filter(ShipmentReturnDetail::success)
                .map(ShipmentReturnDetail::toDeliveryAttempt)
                .collect(Collectors.toSet());
    }
}
