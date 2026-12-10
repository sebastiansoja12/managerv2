package com.warehouse.logistics.infrastructure.adapter.primary;

import java.util.Arrays;

import com.warehouse.terminal.jaxb.DeviceType;
import com.warehouse.terminal.jaxb.TerminalProcessRequestType;

public class DeviceTypeResolver {

    public DeviceType resolve(final Object[] arguments) {
        final TerminalProcessRequestType request = Arrays.stream(arguments)
                .filter(TerminalProcessRequestType.class::isInstance)
                .map(TerminalProcessRequestType.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "DeviceAccessValidator requires a terminal process SOAP request argument"));
        if (request.getDeviceInformation() == null) {
            throw new IllegalArgumentException("Missing device data in SOAP request");
        }
        return request.getDeviceInformation();
    }
}
