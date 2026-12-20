package com.warehouse.logistics.application.port.primary.result;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentMissedDetail(TrackingNumber trackingNumber, int deliveryAttemptNumber, int maxDeliveryAttempts) {
}
