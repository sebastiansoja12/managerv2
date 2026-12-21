package com.warehouse.handovertoken.application.port.primary.command;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.TrackingNumber;
import com.warehouse.handovertoken.domain.vo.HandoverRecipient;

public record IssueHandoverTokenCommand(
        HandoverTokenRequestId requestId,
        ShipmentId shipmentId,
        TrackingNumber trackingNumber,
        OperatorId operatorId,
        HandoverRecipient recipient,
        Instant requestedAt) {
}
