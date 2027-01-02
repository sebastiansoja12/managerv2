package com.warehouse.terminal.domain.vo;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;

public record DeviceTypeChangeCommand(DeviceId deviceId, DeviceType deviceType) {
}
