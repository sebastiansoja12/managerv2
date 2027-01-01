package com.warehouse.process.infrastructure.event;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;

public class DeliveryAttemptNotificationCommunicationEvent extends ServiceCommunicationEvent {

    public DeliveryAttemptNotificationCommunicationEvent(final ProcessId processLogId,
                                                         final ServiceType serviceType,
                                                         final ServiceType targetServiceType,
                                                         final ProcessType processType,
                                                         final ServiceCall serviceCall) {
        super(processLogId, serviceType, targetServiceType, processType, serviceCall);
    }
}
