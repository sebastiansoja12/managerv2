package com.warehouse.terminal.infrastructure.adapter.primary;

import com.warehouse.terminal.domain.model.command.DeviceSettingsRequest;
import com.warehouse.terminal.domain.port.primary.DevicePort;
import com.warehouse.terminal.domain.service.DeviceValidatorService;
import com.warehouse.terminal.domain.vo.DeviceValidationRequest;
import com.warehouse.terminal.dto.DeviceSettingsRequestDto;
import com.warehouse.terminal.dto.DeviceUpdateRequestDto;
import com.warehouse.terminal.event.DeviceEvent;
import com.warehouse.terminal.event.DeviceSettingsEvent;
import com.warehouse.terminal.event.DeviceUpdateEvent;
import com.warehouse.terminal.event.DeviceValidationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DeviceAgentListener {

    private static final Logger log = LoggerFactory.getLogger(DeviceAgentListener.class);

    private final DeviceValidatorService deviceValidatorService;

    private final DevicePort devicePort;

    public DeviceAgentListener(final DeviceValidatorService deviceValidatorService,
                               final DevicePort devicePort) {
        this.deviceValidatorService = deviceValidatorService;
        this.devicePort = devicePort;
    }

    @EventListener
    public void handle(final DeviceValidationEvent event) {
        logEvent(event);
        final DeviceValidationRequest deviceValidationRequest = DeviceValidationRequest.from(event);
        deviceValidatorService.validateDevice(deviceValidationRequest);
    }

    @EventListener
    public void handle(final DeviceUpdateEvent event) {
        logEvent(event);
        final DeviceUpdateRequestDto deviceUpdateRequest = event.getDeviceUpdateRequest();
    }

    @EventListener
    public void handle(final DeviceSettingsEvent event) {
        logEvent(event);
        final DeviceSettingsRequestDto deviceSettingsRequest = event.getRequest();
        devicePort.updateSettings(DeviceSettingsRequest.from(deviceSettingsRequest));
    }

    private void logEvent(final DeviceEvent event) {
        log.info("Detected event: {} at {}", event.getClass().getSimpleName(), event.getTimestamp());
    }
}
