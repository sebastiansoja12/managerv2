package com.warehouse.logistics.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.ProcessId;

public record ProcessCommunication(ProcessId processId,
                                   ProcessType processType,
                                   ServiceType targetService,
                                   Instant startedAt,
                                   String request,
                                   String response,
                                   String faultDescription,
                                   ProblemCode problemCode) {

    public static ProcessCommunication succeeded(final ProcessId processId,
                                                 final ProcessType processType,
                                                 final ServiceType targetService,
                                                 final Instant startedAt,
                                                 final String request,
                                                 final String response) {
        return new ProcessCommunication(processId, processType, targetService, startedAt, request, response, null,
                null);
    }

    public static ProcessCommunication rejected(final ProcessId processId,
                                                final ProcessType processType,
                                                final ServiceType targetService,
                                                final String request,
                                                final String faultDescription) {
        return new ProcessCommunication(processId, processType, targetService, Instant.now(), request, null,
                faultDescription, null);
    }

    public static ProcessCommunication failed(final ProcessId processId,
                                              final ProcessType processType,
                                              final ServiceType targetService,
                                              final Instant startedAt,
                                              final String request,
                                              final RuntimeException exception) {
        return new ProcessCommunication(processId, processType, targetService, startedAt, request, null,
                exception.getMessage(),
                exception instanceof ProblemDetailsException problem ? problem.getCode() : null);
    }
}
