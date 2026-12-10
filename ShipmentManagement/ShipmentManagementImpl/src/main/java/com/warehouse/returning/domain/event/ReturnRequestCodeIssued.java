package com.warehouse.returning.domain.event;

import java.time.Instant;

import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.returning.domain.vo.ReturnRequestCodeState;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

public record ReturnRequestCodeIssued(ReturnRequestShipment shipment, ReturnRequestCodeState code,
                                      Instant timestamp) implements DomainEvent {

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
