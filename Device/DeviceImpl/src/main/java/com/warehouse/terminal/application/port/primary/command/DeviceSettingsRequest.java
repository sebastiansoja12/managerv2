package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;

public class DeviceSettingsRequest {
    private final DeviceId deviceId;
    private final Boolean enableCrossCourierDelivery;
    private final Boolean validateResponsibleUser;
    private final Boolean validateDepartmentCode;

    public DeviceSettingsRequest(final DeviceId deviceId,
            final Boolean enableCrossCourierDelivery,
            final Boolean validateResponsibleUser,
            final Boolean validateDepartmentCode) {
        this.deviceId = deviceId;
        this.enableCrossCourierDelivery = enableCrossCourierDelivery;
        this.validateResponsibleUser = validateResponsibleUser;
        this.validateDepartmentCode = validateDepartmentCode;
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }

    public Boolean getEnableCrossCourierDelivery() {
        return enableCrossCourierDelivery;
    }

    public Boolean isValidateResponsibleUser() {
        return validateResponsibleUser;
    }

    public Boolean isValidateDepartmentCode() {
        return validateDepartmentCode;
    }
}
