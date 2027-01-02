package com.warehouse.terminal.infrastructure.adapter.primary;

import static org.mapstruct.factory.Mappers.getMapper;

import com.warehouse.terminal.application.port.primary.DevicePort;
import com.warehouse.terminal.application.port.primary.DeviceValidationPort;
import com.warehouse.terminal.application.port.primary.command.DeviceValidationRequest;
import com.warehouse.terminal.dto.DeviceSettingsRequestDto;
import com.warehouse.terminal.dto.DeviceUpdateRequestDto;
import com.warehouse.terminal.event.DeviceEvent;
import com.warehouse.terminal.event.DeviceSettingsEvent;
import com.warehouse.terminal.event.DeviceUpdateEvent;
import com.warehouse.terminal.event.DeviceValidationEvent;
import com.warehouse.terminal.infrastructure.adapter.primary.mapper.TerminalRequestMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DeviceAgentListener {

    private static final Logger log = LoggerFactory.getLogger(DeviceAgentListener.class);

    private final DeviceValidationPort deviceValidationPort;

    private final DevicePort devicePort;

    private final TerminalRequestMapper requestMapper = getMapper(TerminalRequestMapper.class);

    public DeviceAgentListener(final DeviceValidationPort deviceValidationPort,
                               final DevicePort devicePort) {
        this.deviceValidationPort = deviceValidationPort;
        this.devicePort = devicePort;
    }

    @EventListener
    public void handle(final DeviceValidationEvent event) {
        logEvent(event);
        final DeviceValidationRequest deviceValidationRequest = this.requestMapper.map(event);
        deviceValidationPort.validateDevice(deviceValidationRequest);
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
        devicePort.updateSettings(this.requestMapper.map(deviceSettingsRequest));
    }

    private void logEvent(final DeviceEvent event) {
        log.info("Detected event: {} at {}", event.getClass().getSimpleName(), event.getTimestamp());
    }
}
