package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public final class ProcessInterrupted extends ProcessChanged {

    public ProcessInterrupted(final ProcessLogSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
