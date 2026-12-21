package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ServiceExchange;

public final class ProcessSupplierAssigned extends ProcessExchangeRegistered {

    public ProcessSupplierAssigned(final ProcessLogSnapshot snapshot,
                                   final ServiceExchange exchange,
                                   final Instant timestamp) {
        super(snapshot, exchange, timestamp);
    }
}
