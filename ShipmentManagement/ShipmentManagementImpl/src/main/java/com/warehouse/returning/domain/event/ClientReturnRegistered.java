package com.warehouse.returning.domain.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;
import com.warehouse.returning.domain.vo.ReturnToken;

public record ClientReturnRegistered(ReturnRequestShipment shipment, TrackingNumber returnTrackingNumber,
                                     ReturnToken returnToken, Instant timestamp) implements DomainEvent {

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
