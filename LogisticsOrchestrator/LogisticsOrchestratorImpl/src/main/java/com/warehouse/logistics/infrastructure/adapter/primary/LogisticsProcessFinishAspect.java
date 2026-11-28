package com.warehouse.logistics.infrastructure.adapter.primary;

import java.time.LocalDateTime;
import java.util.UUID;

import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;

import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.dto.ProcessStatusDto;
import com.warehouse.process.infrastructure.event.ProcessFinishEvent;
import com.warehouse.terminal.jaxb.ProcessResponseType;
import com.warehouse.terminal.response.TerminalResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Aspect
public class LogisticsProcessFinishAspect {

    private static final Logger log = LoggerFactory.getLogger(LogisticsProcessFinishAspect.class);

    private static final String PROCESS_FAILED = "Process failed without error message";

    private final ProcessHubEventPublisher processHubEventPublisher;

    public LogisticsProcessFinishAspect(final ProcessHubEventPublisher processHubEventPublisher) {
        this.processHubEventPublisher = processHubEventPublisher;
    }

    @AfterReturning(
            pointcut = "@annotation(com.warehouse.commonassets.validator.DeviceAccessValidator)",
            returning = "response")
    public void publishProcessFinishEvent(final Object response) {
        try {
            if (response instanceof TerminalResponse terminalResponse) {
                publishProcessFinishEvent(terminalResponse.getProcessId(), resolveFaultDescription(terminalResponse));
            }
            if (response instanceof ProcessResponseType processResponse) {
                publishProcessFinishEvent(processResponse.getProcessId(), resolveFaultDescription(processResponse));
            }
        } finally {
            LogisticsProcessContext.clear();
        }
    }

    private void publishProcessFinishEvent(final String processId, final String faultDescription) {
        if (processId == null || processId.isBlank()) {
            return;
        }
        processHubEventPublisher.publish(new ProcessFinishEvent(
                new ProcessId(UUID.fromString(processId)),
                ServiceType.LOGISTICS_ORCHESTRATOR,
                faultDescription == null ? ProcessStatusDto.SUCCESS : ProcessStatusDto.FAILURE,
                LocalDateTime.now(),
                faultDescription));
    }

    private String resolveFaultDescription(final ProcessResponseType processResponse) {
        if (processResponse.isSuccess()) {
            return null;
        }
        final String errorMessage = processResponse.getErrorMessage();
        return errorMessage != null && !errorMessage.isBlank() ? errorMessage : PROCESS_FAILED;
    }

    private String resolveFaultDescription(final TerminalResponse terminalResponse) {
        if (terminalResponse.getDeliveryReturnResponse() == null
                || terminalResponse.getDeliveryReturnResponse().getDeliveryReturnResponseDetails() == null) {
            return null;
        }
        return terminalResponse.getDeliveryReturnResponse()
                .getDeliveryReturnResponseDetails()
                .stream()
                .filter(detail -> detail.getErrorMessage() != null && !detail.getErrorMessage().isBlank())
                .map(detail -> detail.getErrorMessage())
                .findFirst()
                .orElse(null);
    }

    @AfterThrowing(
            pointcut = "@annotation(com.warehouse.commonassets.validator.DeviceAccessValidator)",
            throwing = "exception")
    public void publishProcessFailureEvent(final Throwable exception) {
        try {
            final ProcessId processId = LogisticsProcessContext.getProcessId();
            log.error("Logistics SOAP process failed. processId={}, message={}",
                    processId != null ? processId.value() : "uninitialized",
                    exception.getMessage(),
                    exception);
            if (processId == null) {
                return;
            }
            processHubEventPublisher.publish(new ProcessFinishEvent(
                    processId,
                    ServiceType.LOGISTICS_ORCHESTRATOR,
                    ProcessStatusDto.FAILURE,
                    LocalDateTime.now(),
                    exception.getMessage()));
        } finally {
            LogisticsProcessContext.clear();
        }
    }
}
