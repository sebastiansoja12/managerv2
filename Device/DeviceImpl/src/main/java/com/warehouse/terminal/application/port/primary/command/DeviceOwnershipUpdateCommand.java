package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.model.OwnershipProfile;

public record DeviceOwnershipUpdateCommand(
        DeviceId deviceId,
        OwnershipProfile ownership
) {
}
