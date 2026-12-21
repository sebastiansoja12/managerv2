package com.warehouse.process.domain.model;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.enumeration.ContentFormat;
import com.warehouse.commonassets.enumeration.ExchangeOutcome;
import com.warehouse.commonassets.enumeration.ExchangeType;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.CommunicationLogId;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TraceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ServiceExchange;

public class CommunicationLogDetail {

    private final CommunicationLogId communicationLogId;
    private final ExchangeType exchangeType;
    private final ProcessType processType;
    private final ServiceType sourceService;
    private final ServiceType targetService;
    private final DeviceId deviceId;
    private final DepartmentCode departmentCode;
    private final UserId createdBy;
    private final String request;
    private final Instant startedAt;
    private final Instant createdAt;
    private final TraceId traceId;
    private UserId updatedBy;
    private String response;
    private ContentFormat contentFormat;
    private ExchangeOutcome outcome;
    private ProblemCode problemCode;
    private String faultDescription;
    private Instant finishedAt;
    private Instant updatedAt;

    private CommunicationLogDetail(final CommunicationLogState state) {
        this.communicationLogId = state.communicationLogId();
        this.exchangeType = state.exchangeType();
        this.processType = state.processType();
        this.sourceService = state.sourceService();
        this.targetService = state.targetService();
        this.deviceId = state.deviceId();
        this.departmentCode = state.departmentCode();
        this.createdBy = state.createdBy();
        this.updatedBy = state.updatedBy();
        this.request = state.request();
        this.response = state.response();
        this.contentFormat = state.contentFormat();
        this.outcome = state.outcome();
        this.problemCode = state.problemCode();
        this.faultDescription = state.faultDescription();
        this.startedAt = state.startedAt();
        this.finishedAt = state.finishedAt();
        this.createdAt = state.createdAt();
        this.updatedAt = state.updatedAt();
        this.traceId = state.traceId();
    }

    static CommunicationLogDetail register(final ExchangeType exchangeType,
                                           final ServiceExchange exchange,
                                           final UserId registeredBy,
                                           final DeviceId deviceId,
                                           final DepartmentCode departmentCode,
                                           final Instant now) {
        final CommunicationLogId id = new CommunicationLogId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
        return new CommunicationLogDetail(new CommunicationLogState(id, exchangeType, exchange.processType(),
                exchange.sourceServiceType(), exchange.targetServiceType(), deviceId, departmentCode, registeredBy,
                registeredBy, exchange.request(), exchange.response(),
                ContentFormat.of(exchange.request(), exchange.response()),
                ExchangeOutcome.of(exchange.faultDescription()), exchange.problemCode(), exchange.faultDescription(),
                exchange.startedAt() != null ? exchange.startedAt() : now,
                exchange.finishedAt() != null ? exchange.finishedAt() : now, now, now, exchange.traceId()));
    }

    static CommunicationLogDetail rehydrate(final CommunicationLogState state) {
        return new CommunicationLogDetail(state);
    }

    void update(final ServiceExchange exchange, final UserId updatedBy, final Instant now) {
        this.response = exchange.response();
        this.faultDescription = exchange.faultDescription();
        this.problemCode = exchange.problemCode();
        this.contentFormat = ContentFormat.of(this.request, this.response);
        this.outcome = ExchangeOutcome.of(this.faultDescription);
        this.finishedAt = exchange.finishedAt() != null ? exchange.finishedAt() : now;
        this.updatedBy = updatedBy;
        this.updatedAt = now;
    }

    CommunicationLogId communicationLogId() {
        return communicationLogId;
    }

    boolean isOlderThan(final CommunicationLogState other) {
        return other.updatedAt() != null && (this.updatedAt == null || other.updatedAt().isAfter(this.updatedAt));
    }

    CommunicationLogState state() {
        return new CommunicationLogState(communicationLogId, exchangeType, processType, sourceService, targetService,
                deviceId, departmentCode, createdBy, updatedBy, request, response, contentFormat, outcome,
                problemCode, faultDescription, startedAt, finishedAt, createdAt, updatedAt, traceId);
    }
}
