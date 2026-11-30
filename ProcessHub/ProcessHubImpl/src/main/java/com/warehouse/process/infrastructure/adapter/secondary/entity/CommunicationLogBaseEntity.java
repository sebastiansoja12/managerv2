package com.warehouse.process.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.vo.CommunicationLogId;

import jakarta.persistence.*;

@MappedSuperclass
@Access(AccessType.FIELD)
public abstract class CommunicationLogBaseEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "communication_log_id", nullable = false))
    private CommunicationLogId communicationLogId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "operator_id"))
    private OperatorId operatorId;

    @Column(name = "device_id")
    @AttributeOverride(name = "value", column = @Column(name = "device_id"))
    private DeviceId deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "process_type")
    private ProcessType processType;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type")
    private ServiceType serviceType;

    @Column(name = "created_by")
    @AttributeOverride(name = "value", column = @Column(name = "created_by"))
    private UserId createdBy;

    @Column(name = "updated_by")
    @AttributeOverride(name = "value", column = @Column(name = "updated_by"))
    private UserId updatedBy;

    @Column(name = "department_code")
    @AttributeOverride(name = "value", column = @Column(name = "department_code"))
    private DepartmentCode departmentCode;

    @Column(name = "source_service")
    private String sourceService;

    @Column(name = "target_service")
    private String targetService;

    @Column(name = "request")
    private String request;

    @Column(name = "response")
    private String response;

    @Column(name = "fault_description")
    private String faultDescription;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    protected CommunicationLogBaseEntity() {
    }

    protected CommunicationLogBaseEntity(final CommunicationLogBaseEntityBuilder<?, ?> builder) {
        this.communicationLogId = builder.communicationLogId;
        this.operatorId = builder.operatorId;
        this.deviceId = builder.deviceId;
        this.processType = builder.processType;
        this.serviceType = builder.serviceType;
        this.createdBy = builder.createdBy;
        this.updatedBy = builder.updatedBy;
        this.departmentCode = builder.departmentCode;
        this.sourceService = builder.sourceService;
        this.targetService = builder.targetService;
        this.request = builder.request;
        this.response = builder.response;
        this.faultDescription = builder.faultDescription;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public CommunicationLogId getCommunicationLogId() { return communicationLogId; }
    public OperatorId getOperatorId() { return operatorId; }
    public DeviceId getDeviceId() { return deviceId; }
    public ProcessType getProcessType() { return processType; }
    public ServiceType getServiceType() { return serviceType; }
    public UserId getCreatedBy() { return createdBy; }
    public UserId getUpdatedBy() { return updatedBy; }
    public DepartmentCode getDepartmentCode() { return departmentCode; }
    public String getSourceService() { return sourceService; }
    public String getTargetService() { return targetService; }
    public String getRequest() { return request; }
    public String getResponse() { return response; }
    public String getFaultDescription() { return faultDescription; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void assignOperator(final OperatorId operatorId) {
        this.operatorId = operatorId;
    }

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
        private OperatorId operatorId;
        private DeviceId deviceId;
        private ProcessType processType;
        private ServiceType serviceType;
        private UserId createdBy;
        private UserId updatedBy;
        private DepartmentCode departmentCode;
        private String sourceService;
        private String targetService;
        private String request;
        private String response;
        private String faultDescription;
        private Instant createdAt;
        private Instant updatedAt;

        public B communicationLogId(final CommunicationLogId communicationLogId) {
            this.communicationLogId = communicationLogId;
            return self();
        }

        public B operatorId(final OperatorId operatorId) {
            this.operatorId = operatorId;
            return self();
        }

        public B deviceId(final DeviceId deviceId) {
            this.deviceId = deviceId;
            return self();
        }

        public B processType(final ProcessType processType) {
            this.processType = processType;
            return self();
        }

        public B serviceType(final ServiceType serviceType) {
            this.serviceType = serviceType;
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

        public B departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return self();
        }

        public B sourceService(final String sourceService) {
            this.sourceService = sourceService;
            return self();
        }

        public B targetService(final String targetService) {
            this.targetService = targetService;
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

        public B faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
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

        protected abstract B self();

        public abstract T build();
    }
}
