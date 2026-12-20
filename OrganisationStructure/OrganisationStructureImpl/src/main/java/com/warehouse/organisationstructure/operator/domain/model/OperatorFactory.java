package com.warehouse.organisationstructure.operator.domain.model;

import java.time.Clock;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorDetails;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorProvisioningDetails;

public class OperatorFactory {

    private final Clock clock;

    public OperatorFactory(final Clock clock) {
        this.clock = clock;
    }

    public Operator create(final OperatorId operatorId,
                           final OperatorDetails details,
                           final OperatorProvisioningDetails provisioningDetails) {
        return Operator.issue(operatorId, details, provisioningDetails, clock.instant());
    }
}
