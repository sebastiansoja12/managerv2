package com.warehouse.process.infrastructure.event;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;

public class ProcessDeviceValidatedEvent extends ServiceCommunicationEvent {

    private final DeviceId deviceId;

    public ProcessDeviceValidatedEvent(final ProcessId processLogId,
                                       final DeviceId deviceId,
                                       final ProcessType processType,
                                       final ServiceType serviceType,
                                       final ServiceCall serviceCall) {
        super(processLogId, serviceType, ServiceType.TERMINAL, processType, serviceCall);
        this.deviceId = deviceId;
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }
}
