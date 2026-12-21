package com.warehouse.process.infrastructure.event;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.ProcessId;

public abstract class ServiceCommunicationEvent extends ProcessChangedEvent implements ProcessLogEvent {

    private final ProcessType processType;
    private final ServiceType targetServiceType;
    private final ServiceCall serviceCall;

    protected ServiceCommunicationEvent(final ProcessId processLogId,
                                        final ServiceType serviceType,
                                        final ServiceType targetServiceType,
                                        final ProcessType processType,
                                        final ServiceCall serviceCall) {
        super(processLogId, serviceType, LocalDateTime.ofInstant(serviceCall.finishedAt(), ZoneId.systemDefault()));
        this.targetServiceType = targetServiceType;
        this.processType = processType;
        this.serviceCall = serviceCall;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public ServiceType getTargetServiceType() {
        return targetServiceType;
    }

    public String getRequest() {
        return serviceCall.request();
    }

    public String getResponse() {
        return serviceCall.response();
    }

    public String getFaultDescription() {
        return serviceCall.faultDescription();
    }

    public ProblemCode getProblemCode() {
        return serviceCall.problemCode();
    }

    public Instant getStartedAt() {
        return serviceCall.startedAt();
    }

    public Instant getFinishedAt() {
        return serviceCall.finishedAt();
    }
}
