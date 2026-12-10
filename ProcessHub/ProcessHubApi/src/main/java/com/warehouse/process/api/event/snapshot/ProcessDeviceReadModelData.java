package com.warehouse.process.api.event.snapshot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.DeviceUserType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProcessDeviceReadModelData(DeviceId deviceId,
                                         DepartmentCode departmentCode,
                                         UserId userId,
                                         DeviceType deviceType,
                                         DeviceUserType deviceUserType,
                                         String version) {
}
