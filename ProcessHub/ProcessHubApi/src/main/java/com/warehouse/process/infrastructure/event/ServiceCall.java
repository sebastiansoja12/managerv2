package com.warehouse.process.infrastructure.event;

import java.time.Instant;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public record ServiceCall(Instant startedAt,
                          Instant finishedAt,
                          String request,
                          String response,
                          String faultDescription,
                          ProblemCode problemCode) {

    public static ServiceCall succeeded(final Instant startedAt, final String request, final String response) {
        return responded(startedAt, request, response, null);
    }

    public static ServiceCall responded(final Instant startedAt, final String request, final String response,
                                        final String faultDescription) {
        return new ServiceCall(startedAt, Instant.now(), request, response, faultDescription, null);
    }

    public static ServiceCall failed(final Instant startedAt, final String request, final RuntimeException exception) {
        return new ServiceCall(startedAt, Instant.now(), request, null, exception.getMessage(),
                exception instanceof ProblemDetailsException problem ? problem.getCode() : null);
    }

    public static ServiceCall recorded(final Instant occurredAt, final String request, final String response,
                                       final String faultDescription) {
        return new ServiceCall(occurredAt, occurredAt, request, response, faultDescription, null);
    }
}
