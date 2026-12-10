package com.warehouse.terminal.domain.exception;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DeviceId;

public class DeviceFieldUpdateNotSupportedException extends ProblemDetailsException {

    private DeviceFieldUpdateNotSupportedException(final String detail) {
        super(ProblemCode.DEVICE_FIELD_UPDATE_NOT_SUPPORTED, 400, detail);
    }

    public static DeviceFieldUpdateNotSupportedException forField(final DeviceId deviceId,
                                                                  final DeviceType deviceType,
                                                                  final String fieldName) {
        final String detail = "Field '" + fieldName + "' is not supported for device type "
                + deviceType + " (deviceId=" + (deviceId != null ? deviceId.value() : null) + ")";
        return new DeviceFieldUpdateNotSupportedException(detail);
    }
}
