package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ServiceExchange;

public abstract class ProcessExchangeRegistered extends ProcessChanged {

    private final ServiceExchange exchange;

    protected ProcessExchangeRegistered(final ProcessLogSnapshot snapshot,
                                        final ServiceExchange exchange,
                                        final Instant timestamp) {
        super(snapshot, timestamp);
        this.exchange = exchange;
    }

    public ServiceExchange getExchange() {
        return exchange;
    }
}
