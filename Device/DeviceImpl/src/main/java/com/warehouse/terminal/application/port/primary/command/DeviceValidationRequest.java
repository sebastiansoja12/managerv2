package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.DeviceUserType;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.Username;

public record DeviceValidationRequest(
        ProcessId processId,
        ServiceType sourceServiceType,
        ServiceType targetServiceType,
        ProcessType processType,
        DeviceId deviceId,
        DepartmentCode departmentCode,
        Username username,
        String version,
        DeviceUserType deviceUserType,
        DeviceType deviceType,
        Boolean active) {
}
