package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ServiceExchange;

public final class ProcessShipmentIdentified extends ProcessExchangeRegistered {

    public ProcessShipmentIdentified(final ProcessLogSnapshot snapshot,
                                                 final ServiceExchange exchange,
                                                 final Instant timestamp) {
        super(snapshot, exchange, timestamp);
    }
}
