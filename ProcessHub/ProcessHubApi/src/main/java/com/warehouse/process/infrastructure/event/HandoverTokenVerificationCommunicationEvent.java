package com.warehouse.process.infrastructure.event;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;

public class HandoverTokenVerificationCommunicationEvent extends ServiceCommunicationEvent {

    public HandoverTokenVerificationCommunicationEvent(final ProcessId processLogId,
                                                       final ServiceType serviceType,
                                                       final ServiceType targetServiceType,
                                                       final ProcessType processType,
                                                       final LocalDateTime createdAt,
                                                       final String request,
                                                       final String response,
                                                       final String faultDescription) {
        super(processLogId, serviceType, targetServiceType, processType, createdAt, request, response,
                faultDescription);
    }
}
