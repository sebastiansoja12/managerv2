package com.warehouse.terminal.event;

import com.warehouse.terminal.dto.DeviceUpdateRequestDto;

import java.time.Instant;

public class DeviceUpdateEvent extends DeviceEvent implements AgentEvent {

    private final DeviceUpdateRequestDto deviceUpdateRequest;

    public DeviceUpdateEvent(final DeviceUpdateRequestDto deviceUpdateRequest, final Instant timestamp) {
        super(timestamp);
        this.deviceUpdateRequest = deviceUpdateRequest;
    }

    public DeviceUpdateRequestDto getDeviceUpdateRequest() {
        return deviceUpdateRequest;
    }

    public static DeviceUpdateEventBuilder builder() {
        return new DeviceUpdateEventBuilder();
    }

    public static class DeviceUpdateEventBuilder {

        private DeviceUpdateRequestDto deviceUpdateRequest;
        private Instant timestamp;

        DeviceUpdateEventBuilder() {
        }

        public DeviceUpdateEventBuilder deviceUpdateRequest(final DeviceUpdateRequestDto deviceUpdateRequest) {
            this.deviceUpdateRequest = deviceUpdateRequest;
            return this;
        }

        public DeviceUpdateEventBuilder timestamp(final Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public DeviceUpdateEvent build() {
            return new DeviceUpdateEvent(deviceUpdateRequest, timestamp);
        }
    }
}
