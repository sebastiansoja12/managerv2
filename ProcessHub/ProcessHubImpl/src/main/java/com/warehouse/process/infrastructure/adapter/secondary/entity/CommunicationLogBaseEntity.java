package com.warehouse.process.infrastructure.adapter.secondary.entity;

import java.time.Instant;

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
import com.warehouse.commonassets.model.BelongsToOperator;

import jakarta.persistence.*;

@MappedSuperclass
@Access(AccessType.FIELD)
public abstract class CommunicationLogBaseEntity extends BelongsToOperator {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "communication_log_id", nullable = false))
    private CommunicationLogId communicationLogId;

    @Enumerated(EnumType.STRING)
    @Column(name = "exchange_type")
    private ExchangeType exchangeType;

    @Enumerated(EnumType.STRING)
    @Column(name = "process_type")
    private ProcessType processType;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_service")
    private ServiceType sourceService;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_service")
    private ServiceType targetService;

    @AttributeOverride(name = "value", column = @Column(name = "device_id"))
    private DeviceId deviceId;

    @AttributeOverride(name = "value", column = @Column(name = "department_code"))
    private DepartmentCode departmentCode;

    @AttributeOverride(name = "value", column = @Column(name = "created_by"))
    private UserId createdBy;

    @AttributeOverride(name = "value", column = @Column(name = "updated_by"))
    private UserId updatedBy;

    @Column(name = "request")
    private String request;

    @Column(name = "response")
    private String response;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_format")
    private ContentFormat contentFormat;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome")
    private ExchangeOutcome outcome;

    @Enumerated(EnumType.STRING)
    @Column(name = "problem_code")
    private ProblemCode problemCode;

    @Column(name = "fault_description")
    private String faultDescription;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @AttributeOverride(name = "value", column = @Column(name = "trace_id"))
    private TraceId traceId;

    protected CommunicationLogBaseEntity() {
    }

    protected CommunicationLogBaseEntity(final CommunicationLogBaseEntityBuilder<?, ?> builder) {
        this.communicationLogId = builder.communicationLogId;
        this.exchangeType = builder.exchangeType;
        this.processType = builder.processType;
        this.sourceService = builder.sourceService;
        this.targetService = builder.targetService;
        this.deviceId = builder.deviceId;
        this.departmentCode = builder.departmentCode;
        this.createdBy = builder.createdBy;
        this.updatedBy = builder.updatedBy;
        this.request = builder.request;
        this.response = builder.response;
        this.contentFormat = builder.contentFormat;
        this.outcome = builder.outcome;
        this.problemCode = builder.problemCode;
        this.faultDescription = builder.faultDescription;
        this.startedAt = builder.startedAt;
        this.finishedAt = builder.finishedAt;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.traceId = builder.traceId;
    }

    public CommunicationLogId getCommunicationLogId() { return communicationLogId; }
    public ExchangeType getExchangeType() { return exchangeType; }
    public ProcessType getProcessType() { return processType; }
    public ServiceType getSourceService() { return sourceService; }
    public ServiceType getTargetService() { return targetService; }
    public DeviceId getDeviceId() { return deviceId; }
    public DepartmentCode getDepartmentCode() { return departmentCode; }
    public UserId getCreatedBy() { return createdBy; }
    public UserId getUpdatedBy() { return updatedBy; }
    public String getRequest() { return request; }
    public String getResponse() { return response; }
    public ContentFormat getContentFormat() { return contentFormat; }
    public ExchangeOutcome getOutcome() { return outcome; }
    public ProblemCode getProblemCode() { return problemCode; }
    public String getFaultDescription() { return faultDescription; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public TraceId getTraceId() { return traceId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CommunicationLogBaseEntity)) return false;
        CommunicationLogBaseEntity that = (CommunicationLogBaseEntity) o;
        return communicationLogId != null && communicationLogId.equals(that.communicationLogId);
    }

    @Override
    public int hashCode() {
        return 31;
    }

    public abstract static class CommunicationLogBaseEntityBuilder<T extends CommunicationLogBaseEntity, B extends CommunicationLogBaseEntityBuilder<T, B>> {

        private CommunicationLogId communicationLogId;
        private ExchangeType exchangeType;
        private ProcessType processType;
        private ServiceType sourceService;
        private ServiceType targetService;
        private DeviceId deviceId;
        private DepartmentCode departmentCode;
        private UserId createdBy;
        private UserId updatedBy;
        private String request;
        private String response;
        private ContentFormat contentFormat;
        private ExchangeOutcome outcome;
        private ProblemCode problemCode;
        private String faultDescription;
        private Instant startedAt;
        private Instant finishedAt;
        private Instant createdAt;
        private Instant updatedAt;
        private TraceId traceId;

        public B communicationLogId(final CommunicationLogId communicationLogId) {
            this.communicationLogId = communicationLogId;
            return self();
        }

        public B exchangeType(final ExchangeType exchangeType) {
            this.exchangeType = exchangeType;
            return self();
        }

        public B processType(final ProcessType processType) {
            this.processType = processType;
            return self();
        }

        public B sourceService(final ServiceType sourceService) {
            this.sourceService = sourceService;
            return self();
        }

        public B targetService(final ServiceType targetService) {
            this.targetService = targetService;
            return self();
        }

        public B deviceId(final DeviceId deviceId) {
            this.deviceId = deviceId;
            return self();
        }

        public B departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return self();
        }

        public B createdBy(final UserId createdBy) {
            this.createdBy = createdBy;
            return self();
        }

        public B updatedBy(final UserId updatedBy) {
            this.updatedBy = updatedBy;
            return self();
        }

        public B request(final String request) {
            this.request = request;
            return self();
        }

        public B response(final String response) {
            this.response = response;
            return self();
        }

        public B contentFormat(final ContentFormat contentFormat) {
            this.contentFormat = contentFormat;
            return self();
        }

        public B outcome(final ExchangeOutcome outcome) {
            this.outcome = outcome;
            return self();
        }

        public B problemCode(final ProblemCode problemCode) {
            this.problemCode = problemCode;
            return self();
        }

        public B faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
            return self();
        }

        public B startedAt(final Instant startedAt) {
            this.startedAt = startedAt;
            return self();
        }

        public B finishedAt(final Instant finishedAt) {
            this.finishedAt = finishedAt;
            return self();
        }

        public B createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return self();
        }

        public B updatedAt(final Instant updatedAt) {
            this.updatedAt = updatedAt;
            return self();
        }

        public B traceId(final TraceId traceId) {
            this.traceId = traceId;
            return self();
        }

        protected abstract B self();

        public abstract T build();
    }
}
