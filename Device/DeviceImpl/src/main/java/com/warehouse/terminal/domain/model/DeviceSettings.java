package com.warehouse.terminal.domain.model;

import com.warehouse.commonassets.identificator.DeviceId;

public class DeviceSettings {
    private DeviceId deviceId;
    private Boolean crossCourierDelivery;
    private Boolean validateResponsibleUser;
    private Boolean validateDepartmentCode;

    public DeviceSettings() {
    }

    public DeviceSettings(final DeviceId deviceId,
                          final Boolean crossCourierDelivery,
                          final Boolean validateResponsibleUser,
                          final Boolean validateDepartmentCode) {
        this.deviceId = deviceId;
        this.crossCourierDelivery = crossCourierDelivery;
        this.validateResponsibleUser = validateResponsibleUser;
        this.validateDepartmentCode = validateDepartmentCode;
    }

    public static DeviceSettings empty() {
        return new DeviceSettings();
    }

    public DeviceId deviceId() {
        return deviceId;
    }

    public Boolean crossCourierDelivery() {
        return crossCourierDelivery;
    }

    public Boolean validateResponsibleUser() {
        return validateResponsibleUser;
    }

    public Boolean validateDepartmentCode() {
        return validateDepartmentCode;
    }
}
