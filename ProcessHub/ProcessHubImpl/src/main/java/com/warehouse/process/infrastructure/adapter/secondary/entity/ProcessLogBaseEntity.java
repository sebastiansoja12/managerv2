package com.warehouse.process.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.enumeration.ProcessStatus;

import jakarta.persistence.*;

@MappedSuperclass
@Access(AccessType.FIELD)
public abstract class ProcessLogBaseEntity {

    @EmbeddedId
    @AttributeOverride(
            name = "value",
            column = @Column(name = "process_id", nullable = false, columnDefinition = "UUID")
    )
    private ProcessId processId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "operator_id"))
    private OperatorId operatorId;

    @Column(name = "request")
    private String request;

    @Column(name = "response")
    private String response;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ProcessStatus status;

    @Column(name = "fault_description")
    private String faultDescription;

    @Embedded
    private DeviceInformationEmbeddable deviceInformation;

    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP")
    private Instant createdAt;

    @Column(name = "modified_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP")
    private Instant modifiedAt;

    protected ProcessLogBaseEntity() {
    }

    protected ProcessLogBaseEntity(final ProcessLogBaseEntityBuilder<?, ?> builder) {
        this.processId = builder.processId;
        this.operatorId = builder.operatorId;
        this.request = builder.request;
        this.response = builder.response;
        this.status = builder.status;
        this.faultDescription = builder.faultDescription;
        this.deviceInformation = builder.deviceInformation;
        this.createdAt = builder.createdAt;
        this.modifiedAt = builder.modifiedAt;
    }

    public ProcessId getProcessId() {
        return processId;
    }

    public OperatorId getOperatorId() {
        return operatorId;
    }

    public void assignOperator(final OperatorId operatorId) {
        this.operatorId = operatorId;
    }

    public String getRequest() {
        return request;
    }

    public String getResponse() {
        return response;
    }

    public ProcessStatus getStatus() {
        return status;
    }

    public String getFaultDescription() {
        return faultDescription;
    }

    public DeviceInformationEmbeddable getDeviceInformation() {
        return deviceInformation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getModifiedAt() {
        return modifiedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProcessLogBaseEntity)) return false;
        ProcessLogBaseEntity that = (ProcessLogBaseEntity) o;
        return processId != null && processId.equals(that.processId);
    }

    @Override
    public int hashCode() {
        return 31;
    }

    public abstract static class ProcessLogBaseEntityBuilder<T extends ProcessLogBaseEntity, B extends ProcessLogBaseEntityBuilder<T, B>> {

        private ProcessId processId;
        private OperatorId operatorId;
        private String request;
        private String response;
        private ProcessStatus status;
        private String faultDescription;
        private DeviceInformationEmbeddable deviceInformation;
        private Instant createdAt;
        private Instant modifiedAt;

        public B processId(final ProcessId processId) {
            this.processId = processId;
            return self();
        }

        public B operatorId(final OperatorId operatorId) {
            this.operatorId = operatorId;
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

        public B status(final ProcessStatus status) {
            this.status = status;
            return self();
        }

        public B faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
            return self();
        }

        public B deviceInformation(final DeviceInformationEmbeddable deviceInformation) {
            this.deviceInformation = deviceInformation;
            return self();
        }

        public B createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return self();
        }

        public B modifiedAt(final Instant modifiedAt) {
            this.modifiedAt = modifiedAt;
            return self();
        }

        protected abstract B self();

        public abstract T build();
    }
}
