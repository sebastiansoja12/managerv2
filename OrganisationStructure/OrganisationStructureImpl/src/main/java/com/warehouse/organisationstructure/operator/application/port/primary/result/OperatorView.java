package com.warehouse.organisationstructure.operator.application.port.primary.result;

import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

public record OperatorView(OperatorSnapshot operator, OperatorConfiguration configuration) {
}
