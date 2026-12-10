package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public final class ProcessResponseChanged extends ProcessChanged {

    private final String response;

    public ProcessResponseChanged(final ProcessLogSnapshot snapshot,
                                  final String response,
                                  final Instant timestamp) {
        super(snapshot, timestamp);
        this.response = response;
    }

    public String getResponse() {
        return response;
    }
}
