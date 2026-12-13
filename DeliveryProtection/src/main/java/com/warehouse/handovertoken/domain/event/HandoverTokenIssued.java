package com.warehouse.handovertoken.domain.event;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.TrackingNumber;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.handovertoken.domain.vo.HandoverRecipient;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;
import com.warehouse.handovertoken.domain.vo.HandoverTokenSnapshot;

public record HandoverTokenIssued(
        HandoverTokenSnapshot snapshot,
        TrackingNumber trackingNumber,
        HandoverTokenCode code,
        HandoverRecipient recipient,
        Instant timestamp) implements DomainEvent {

    @Override
    public String toString() {
        return "HandoverTokenIssued[snapshot=" + snapshot + ", trackingNumber=" + trackingNumber + ", timestamp="
                + timestamp + "]";
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
