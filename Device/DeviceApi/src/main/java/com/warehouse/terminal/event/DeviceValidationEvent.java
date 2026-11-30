package com.warehouse.terminal.event;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.terminal.dto.DeviceValidationRequestDto;

public class DeviceValidationEvent extends DeviceEvent implements AgentEvent {

    private final DeviceValidationRequestDto deviceValidationRequest;
    private final ProcessId processId;
    private final ProcessType processType;
    private final ServiceType sourceServiceType;
    private final ServiceType targetServiceType;

    public DeviceValidationEvent(
            final DeviceValidationRequestDto deviceValidationRequest, final Instant timestamp, final ProcessId processId,
            final ProcessType processType,
            final ServiceType sourceServiceType) {
        super(timestamp);
        this.deviceValidationRequest = deviceValidationRequest;
        this.processId = processId;
        this.processType = processType;
        this.sourceServiceType = sourceServiceType;
        this.targetServiceType = ServiceType.TERMINAL;
    }

    public DeviceValidationRequestDto getDeviceValidationRequest() {
        return deviceValidationRequest;
    }

    public ProcessId getProcessId() {
        return processId;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public ServiceType getSourceServiceType() {
        return sourceServiceType;
    }

    public ServiceType getTargetServiceType() {
        return targetServiceType;
    }

    public static DeviceValidationEventBuilder builder() {
        return new DeviceValidationEventBuilder();
    }

    public static class DeviceValidationEventBuilder {

        private DeviceValidationRequestDto deviceValidationRequest;
        private Instant timestamp;
        private ProcessId processId;
        private ProcessType processType;
        private ServiceType sourceServiceType;

        DeviceValidationEventBuilder() {
        }

        public DeviceValidationEventBuilder deviceValidationRequest(final DeviceValidationRequestDto deviceValidationRequest) {
            this.deviceValidationRequest = deviceValidationRequest;
            return this;
        }

        public DeviceValidationEventBuilder timestamp(final Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public DeviceValidationEventBuilder processId(final ProcessId processId) {
            this.processId = processId;
            return this;
        }

        public DeviceValidationEventBuilder processType(final ProcessType processType) {
            this.processType = processType;
            return this;
        }

        public DeviceValidationEventBuilder sourceServiceType(final ServiceType sourceServiceType) {
            this.sourceServiceType = sourceServiceType;
            return this;
        }

        public DeviceValidationEvent build() {
            return new DeviceValidationEvent(deviceValidationRequest, timestamp, processId, processType, sourceServiceType);
        }
    }
}
