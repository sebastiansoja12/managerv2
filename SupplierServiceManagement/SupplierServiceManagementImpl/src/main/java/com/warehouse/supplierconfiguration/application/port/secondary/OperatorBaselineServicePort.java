package com.warehouse.supplierconfiguration.application.port.secondary;

import com.warehouse.supplierconfiguration.domain.vo.OperatorBaseline;

public interface OperatorBaselineServicePort {

    OperatorBaseline currentBaseline();
}
