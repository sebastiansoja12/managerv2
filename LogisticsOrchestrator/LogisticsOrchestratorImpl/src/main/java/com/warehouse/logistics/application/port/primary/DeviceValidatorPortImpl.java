package com.warehouse.logistics.application.port.primary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.secondary.CurrentUserServicePort;
import com.warehouse.logistics.application.port.secondary.DeviceAgentServicePort;
import com.warehouse.commonassets.enumeration.TerminalUserRole;
import com.warehouse.logistics.domain.exception.TerminalProcessNotAllowedException;
import com.warehouse.logistics.application.port.secondary.DeviceValidateCommand;
import com.warehouse.terminal.DeviceInformation;

public class DeviceValidatorPortImpl implements DeviceValidatorPort {

    private final DeviceAgentServicePort deviceAgentServicePort;

    private final CurrentUserServicePort currentUserServicePort;

    public DeviceValidatorPortImpl(final DeviceAgentServicePort deviceAgentServicePort,
                                   final CurrentUserServicePort currentUserServicePort) {
        this.deviceAgentServicePort = deviceAgentServicePort;
        this.currentUserServicePort = currentUserServicePort;
    }

    @Override
    public void validateDevice(final ProcessId processId,
                               final ProcessType processType,
                               final DeviceInformation deviceInformation) {
        final TerminalUserRole role = currentUserServicePort.currentTerminalUserRole();
        if (!role.allows(processType)) {
            throw new TerminalProcessNotAllowedException("Role %s is not allowed to run %s process"
                    .formatted(role, processType));
        }
        deviceAgentServicePort.validateDevice(new DeviceValidateCommand(processId, processType, deviceInformation));
    }
}
