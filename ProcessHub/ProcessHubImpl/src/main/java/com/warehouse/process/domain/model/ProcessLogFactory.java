package com.warehouse.process.domain.model;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.identificator.ProcessId;

public class ProcessLogFactory {

    private final Clock clock;

    public ProcessLogFactory(final Clock clock) {
        this.clock = clock;
    }

    public ProcessLog initialize(final String request, final DeviceInformation deviceInformation) {
        return ProcessLog.initialize(new ProcessId(UUID.randomUUID()), request, deviceInformation, Instant.now(clock));
    }
}
