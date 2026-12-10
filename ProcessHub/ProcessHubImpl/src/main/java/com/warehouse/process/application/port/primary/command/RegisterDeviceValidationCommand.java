package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.vo.DeviceValidation;

public record RegisterDeviceValidationCommand(ProcessId processId, DeviceValidation deviceValidation) {
}
