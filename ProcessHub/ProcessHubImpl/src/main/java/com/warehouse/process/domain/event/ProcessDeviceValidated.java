package com.warehouse.process.domain.event;

import java.time.Instant;

import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public final class ProcessDeviceValidated extends ProcessChanged {

    private final DeviceValidation deviceValidation;

    public ProcessDeviceValidated(final ProcessLogSnapshot snapshot,
                                  final DeviceValidation deviceValidation,
                                  final Instant timestamp) {
        super(snapshot, timestamp);
        this.deviceValidation = deviceValidation;
    }

    public DeviceValidation getDeviceValidation() {
        return deviceValidation;
    }
}
