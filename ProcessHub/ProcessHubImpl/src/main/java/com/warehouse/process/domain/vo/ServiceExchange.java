package com.warehouse.process.domain.vo;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;

public record ServiceExchange(
        ServiceType sourceServiceType,
        ServiceType targetServiceType,
        ProcessType processType,
        String request,
        String response,
        String faultDescription) {
}
