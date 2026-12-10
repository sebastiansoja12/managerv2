package com.warehouse.terminal.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DeviceId;

public class DeviceNotFoundException extends ProblemDetailsException {

    private DeviceNotFoundException(final String detail) {
        super(ProblemCode.DEVICE_NOT_FOUND, 404, detail);
    }

    public static DeviceNotFoundException forDeviceId(final DeviceId deviceId) {
        final String detail = "Device with id "
                + (deviceId != null ? deviceId.value() : null)
                + " was not found";
        return new DeviceNotFoundException(detail);
    }
}
