package com.warehouse.process.application.port.primary;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import com.warehouse.process.application.service.InFlightProcessService;

public class InFlightProcessPortImpl implements InFlightProcessPort {

    private final InFlightProcessService inFlightProcessService;
    private final Clock clock;
    private final Duration idleTimeout;

    public InFlightProcessPortImpl(final InFlightProcessService inFlightProcessService,
                                   final Clock clock,
                                   final Duration idleTimeout) {
        this.inFlightProcessService = inFlightProcessService;
        this.clock = clock;
        this.idleTimeout = idleTimeout;
    }

    @Override
    public void storeAbandoned() {
        this.inFlightProcessService.storeUnchangedSince(Instant.now(this.clock).minus(this.idleTimeout));
    }

    @Override
    public void storeAll() {
        this.inFlightProcessService.storeAll();
    }
}
