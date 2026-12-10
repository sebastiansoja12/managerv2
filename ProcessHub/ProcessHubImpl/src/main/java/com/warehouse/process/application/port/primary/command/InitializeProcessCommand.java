package com.warehouse.process.application.port.primary.command;

import com.warehouse.process.domain.model.DeviceInformation;

public record InitializeProcessCommand(String request, DeviceInformation deviceInformation) {
}
