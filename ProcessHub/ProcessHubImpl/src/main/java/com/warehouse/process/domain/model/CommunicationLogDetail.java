package com.warehouse.process.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.context.DomainContext;
import com.warehouse.process.domain.vo.CommunicationLogId;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public class CommunicationLogDetail {

    private final CommunicationLogId communicationLogId;
    private Instant createdAt;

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
    private Instant updatedAt;
    private String faultDescription;

    private CommunicationLogDetail(final CommunicationLogId communicationLogId,
                                   final DeviceId deviceId,
                                   final ProcessType processType,
                                   final ServiceType serviceType,
                                   final UserId createdBy,
                                   final UserId updatedBy,
                                   final DepartmentCode departmentCode,
                                   final String sourceService,
                                   final String targetService,
                                   final String request,
                                   final String response,
                                   final Instant createdAt,
                                   final Instant updatedAt,
                                   final String faultDescription) {
        final Instant now = Instant.now();
        this.communicationLogId = communicationLogId;
        this.deviceId = deviceId;
        this.processType = processType;
        this.serviceType = serviceType;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.departmentCode = departmentCode;
        this.sourceService = sourceService;
        this.targetService = targetService;
        this.request = request;
        this.response = response;
        this.createdAt = createdAt != null ? createdAt : now;
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        this.faultDescription = faultDescription;
    }

    public static CommunicationLogDetail newLog(final CommunicationLogId id,
                                                final ProcessType processType,
                                                final ServiceType serviceType) {
        final Instant now = Instant.now();
        return CommunicationLogDetail.builder()
                .communicationLogId(id)
                .processType(processType)
                .serviceType(serviceType)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void applyShipmentUpdate(final ShipmentUpdated shipmentUpdated) {
        this.deviceId = shipmentUpdated.deviceId();
        this.sourceService = shipmentUpdated.sourceService();
        this.targetService = shipmentUpdated.targetService();
        this.createdBy = shipmentUpdated.createdBy();
        this.updatedBy = shipmentUpdated.createdBy();
        this.departmentCode = shipmentUpdated.departmentCode();
        this.processType = shipmentUpdated.processType();
        this.serviceType = shipmentUpdated.serviceType();
        this.request = shipmentUpdated.request();
        this.response = shipmentUpdated.response();
        markAsModified();
    }

    public void applyDeviceValidation(final DeviceValidation deviceValidation) {
        this.deviceId = deviceValidation.deviceId();
        this.sourceService = deviceValidation.sourceServiceType().name();
        this.targetService = deviceValidation.targetServiceType().name();
        this.request = deviceValidation.request();
        this.response = deviceValidation.response();
        this.faultDescription = deviceValidation.faultDescription();
        this.createdAt = Instant.now();
        this.updatedBy = DomainContext.currentUserServicePort().getCurrentUserId();
        this.createdBy = DomainContext.currentUserServicePort().getCurrentUserId();
    }

    public void changeSourceService(final String sourceService) {
        this.sourceService = sourceService;
        markAsModified();
    }

    public void changeTargetService(final String targetService) {
        this.targetService = targetService;
        markAsModified();
    }

    public void changeFaultDescription(final String faultDescription) {
        this.faultDescription = faultDescription;
        markAsModified();
    }

    public void changeResponse(final String response) {
        this.response = response;
        markAsModified();
    }

    public void changeRequest(final String request) {
        this.request = request;
        markAsModified();
    }

    public void changeDeviceId(final DeviceId deviceId) {
        this.deviceId = deviceId;
        markAsModified();
    }

    public void changeDepartmentCode(final DepartmentCode departmentCode) {
        this.departmentCode = departmentCode;
        markAsModified();
    }

    public void changeCreatedBy(final UserId createdBy) {
        this.createdBy = createdBy;
        markAsModified();
    }

    public void changeUpdatedBy(final UserId updatedBy) {
        this.updatedBy = updatedBy;
        markAsModified();
    }

    public void changeProcessType(final ProcessType processType) {
        this.processType = processType;
        markAsModified();
    }

    public void changeServiceType(final ServiceType serviceType) {
        this.serviceType = serviceType;
        markAsModified();
    }

    public void changeServices(final String sourceService, final String targetService) {
        this.sourceService = sourceService;
        this.targetService = targetService;
        markAsModified();
    }

    private void markAsModified() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return communicationLogId.value();
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public CommunicationLogId getCommunicationLogId() {
        return communicationLogId;
    }

    public String getFaultDescription() {
        return faultDescription;
    }

    public String getRequest() {
        return request;
    }

    public String getResponse() {
        return response;
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public String getSourceService() {
        return sourceService;
    }

    public String getTargetService() {
        return targetService;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UserId getCreatedBy() {
        return createdBy;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }

    public UserId getUpdatedBy() {
        return updatedBy;
    }

    public static CommunicationLogDetailBuilder builder() {
        return new CommunicationLogDetailBuilder();
    }

    public static class CommunicationLogDetailBuilder {

        private CommunicationLogId communicationLogId;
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
        private Instant createdAt;
        private Instant updatedAt;
        private String faultDescription;

        CommunicationLogDetailBuilder() {
        }

        public CommunicationLogDetailBuilder communicationLogId(final CommunicationLogId communicationLogId) {
            this.communicationLogId = communicationLogId;
            return this;
        }

        public CommunicationLogDetailBuilder deviceId(final DeviceId deviceId) {
            this.deviceId = deviceId;
            return this;
        }

        public CommunicationLogDetailBuilder processType(final ProcessType processType) {
            this.processType = processType;
            return this;
        }

        public CommunicationLogDetailBuilder serviceType(final ServiceType serviceType) {
            this.serviceType = serviceType;
            return this;
        }

        public CommunicationLogDetailBuilder createdBy(final UserId createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public CommunicationLogDetailBuilder updatedBy(final UserId updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }

        public CommunicationLogDetailBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public CommunicationLogDetailBuilder sourceService(final String sourceService) {
            this.sourceService = sourceService;
            return this;
        }

        public CommunicationLogDetailBuilder targetService(final String targetService) {
            this.targetService = targetService;
            return this;
        }

        public CommunicationLogDetailBuilder request(final String request) {
            this.request = request;
            return this;
        }

        public CommunicationLogDetailBuilder response(final String response) {
            this.response = response;
            return this;
        }

        public CommunicationLogDetailBuilder createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public CommunicationLogDetailBuilder updatedAt(final Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public CommunicationLogDetailBuilder faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
            return this;
        }

        public CommunicationLogDetail build() {
            return new CommunicationLogDetail(communicationLogId, deviceId, processType, serviceType, createdBy, updatedBy, departmentCode, sourceService, targetService, request, response, createdAt, updatedAt, faultDescription);
        }
    }
}
