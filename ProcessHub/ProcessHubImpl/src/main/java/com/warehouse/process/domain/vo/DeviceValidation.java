package com.warehouse.process.domain.vo;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DeviceId;

public record DeviceValidation(DeviceId deviceId,
                               ProcessType processType,
                               ServiceType sourceServiceType,
                               ServiceType targetServiceType,
                               String request,
                               String response,
                               String faultDescription) {
}
