package com.warehouse.process.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.TraceId;

public record ServiceExchange(
        ServiceType sourceServiceType,
        ServiceType targetServiceType,
        ProcessType processType,
        String request,
        String response,
        String faultDescription,
        ProblemCode problemCode,
        Instant startedAt,
        Instant finishedAt,
        TraceId traceId) {
}
