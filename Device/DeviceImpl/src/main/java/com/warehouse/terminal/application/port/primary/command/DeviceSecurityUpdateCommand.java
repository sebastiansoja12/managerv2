package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.vo.SecurityProfile;

public record DeviceSecurityUpdateCommand(
        DeviceId deviceId,
        SecurityProfile security
) {
}
