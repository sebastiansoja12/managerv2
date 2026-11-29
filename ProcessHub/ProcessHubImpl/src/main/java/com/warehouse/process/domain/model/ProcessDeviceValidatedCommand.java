package com.warehouse.process.domain.model;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;

import java.time.LocalDateTime;

public class ProcessDeviceValidatedCommand {
    private ProcessId processId;
    private DeviceId deviceId;
    private ProcessType processType;
    private ServiceType sourceServiceType;
    private ServiceType targetServiceType;
    private LocalDateTime timestamp;
    private String request;
    private String response;
    private String faultDescription;

    ProcessDeviceValidatedCommand(final ProcessId processId,
                                  final DeviceId deviceId,
                                  final ProcessType processType,
                                  final ServiceType sourceServiceType,
                                  final ServiceType targetServiceType,
                                  final LocalDateTime timestamp,
                                  final String request,
                                  final String response,
                                  final String faultDescription) {
        this.processId = processId;
        this.deviceId = deviceId;
        this.processType = processType;
        this.sourceServiceType = sourceServiceType;
        this.targetServiceType = targetServiceType;
        this.timestamp = timestamp;
        this.request = request;
        this.response = response;
        this.faultDescription = faultDescription;
    }

    public String getRequest() {
        return request;
    }

    public String getResponse() {
        return response;
    }

    public String getFaultDescription() {
        return faultDescription;
    }


    public DeviceId getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(final DeviceId deviceId) {
        this.deviceId = deviceId;
    }

    public ProcessId getProcessId() {
        return processId;
    }

    public void setProcessId(final ProcessId processId) {
        this.processId = processId;
    }

    public ServiceType getSourceServiceType() {
        return sourceServiceType;
    }

    public void setSourceServiceType(final ServiceType sourceServiceType) {
        this.sourceServiceType = sourceServiceType;
    }

    public ServiceType getTargetServiceType() {
        return targetServiceType;
    }

    public void setTargetServiceType(final ServiceType targetServiceType) {
        this.targetServiceType = targetServiceType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public void setProcessType(final ProcessType processType) {
        this.processType = processType;
    }

    public static ProcessDeviceValidatedCommandBuilder builder() {
        return new ProcessDeviceValidatedCommandBuilder();
    }

    public static class ProcessDeviceValidatedCommandBuilder {

        private ProcessId processId;
        private DeviceId deviceId;
        private ProcessType processType;
        private ServiceType sourceServiceType;
        private ServiceType targetServiceType;
        private LocalDateTime timestamp;
        private String request;
        private String response;
        private String faultDescription;

        ProcessDeviceValidatedCommandBuilder() {
        }

        public ProcessDeviceValidatedCommandBuilder processId(final ProcessId processId) {
            this.processId = processId;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder deviceId(final DeviceId deviceId) {
            this.deviceId = deviceId;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder processType(final ProcessType processType) {
            this.processType = processType;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder sourceServiceType(final ServiceType sourceServiceType) {
            this.sourceServiceType = sourceServiceType;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder targetServiceType(final ServiceType targetServiceType) {
            this.targetServiceType = targetServiceType;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder timestamp(final LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder request(final String request) {
            this.request = request;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder response(final String response) {
            this.response = response;
            return this;
        }

        public ProcessDeviceValidatedCommandBuilder faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
            return this;
        }

        public ProcessDeviceValidatedCommand build() {
            return new ProcessDeviceValidatedCommand(processId, deviceId, processType, sourceServiceType, targetServiceType, timestamp, request, response, faultDescription);
        }
    }
}
