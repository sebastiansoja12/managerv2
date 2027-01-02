package com.warehouse.terminal.application.port.primary;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.application.port.primary.command.DeviceValidationRequest;

public interface DeviceValidationPort {
    void validateDepartment(final String departmentCode);
    void validateTerminalVersion(final DeviceId deviceId);
    void validateDevice(final DeviceValidationRequest request);
}
