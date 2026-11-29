package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.platformadministration.application.port.primary.SystemVariablePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

public class SystemVariableStartupPublisher {

    private static final Logger log = LoggerFactory.getLogger(SystemVariableStartupPublisher.class);

    private final SystemVariablePort systemVariablePort;

    public SystemVariableStartupPublisher(final SystemVariablePort systemVariablePort) {
        this.systemVariablePort = systemVariablePort;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void republish() {
        try {
            systemVariablePort.republishStored();
        } catch (final RuntimeException exception) {
            log.warn("Could not republish system variables on startup", exception);
        }
    }
}
