package com.warehouse.process.infrastructure.adapter.primary;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.exception.ProcessException;
import com.warehouse.commonassets.exception.ProcessFailureDetails;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ProcessFailureHandler {

    private static final Logger log = LoggerFactory.getLogger(ProcessFailureHandler.class);

    private final ProcessPort processPort;

    public ProcessFailureHandler(final ProcessPort processPort) {
        this.processPort = processPort;
    }

    @ExceptionHandler(ProcessException.class)
    public void handle(final ProcessException ex) {
        final ProcessFailureDetails failureDetails = ex.getProcessFailureDetails();
        log.warn("Process exception occurred. processId={}, occurredAt={}, message={}",
                failureDetails.getProcessId(),
                failureDetails.getOccurredAt(),
                failureDetails.getExceptionMessage(),
                ex);
        this.processPort.finish(new FinishProcessCommand(
                failureDetails.getProcessId(), ProcessStatus.FAILURE, failureDetails.getExceptionMessage()));
    }
}
