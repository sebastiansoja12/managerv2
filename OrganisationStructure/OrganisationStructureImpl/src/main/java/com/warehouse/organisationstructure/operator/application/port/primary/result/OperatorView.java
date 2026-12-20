package com.warehouse.organisationstructure.operator.application.port.primary.result;

import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

public record OperatorView(OperatorSnapshot operator, OperatorConfiguration configuration) {
}
