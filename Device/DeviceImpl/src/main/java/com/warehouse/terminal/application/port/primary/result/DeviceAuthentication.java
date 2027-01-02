package com.warehouse.terminal.application.port.primary.result;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.domain.model.Device;

public record DeviceAuthentication(Device device, UserId userId, Username username, DepartmentId departmentId) {
}
