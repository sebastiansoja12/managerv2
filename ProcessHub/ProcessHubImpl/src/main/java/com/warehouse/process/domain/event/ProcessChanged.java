package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public abstract class ProcessChanged implements ProcessEvent {

    private final ProcessLogSnapshot snapshot;
    private final Instant timestamp;

    protected ProcessChanged(final ProcessLogSnapshot snapshot, final Instant timestamp) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
    }

    @Override
    public ProcessLogSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
