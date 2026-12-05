package com.warehouse.returntoken.domain.event;

import java.time.Instant;

import com.warehouse.returntoken.domain.vo.ReturnTokenSnapshot;

public abstract class ReturnTokenChanged implements ReturnTokenEvent {

    private final ReturnTokenSnapshot snapshot;
    private final Instant timestamp;

    protected ReturnTokenChanged(final ReturnTokenSnapshot snapshot, final Instant timestamp) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
    }

    public ReturnTokenSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
