package com.warehouse.process.infrastructure.event;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;

public class ProcessShipmentRejectedEvent extends ServiceCommunicationEvent {

    public ProcessShipmentRejectedEvent(final ProcessId processLogId,
                                        final ServiceType serviceType,
                                        final ServiceCall serviceCall) {
        super(processLogId, serviceType, ServiceType.SHIPMENT_MANAGEMENT, ProcessType.REJECT, serviceCall);
    }
}
