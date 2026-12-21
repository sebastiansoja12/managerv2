package com.warehouse.organisationstructure.operator.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;

public record OperatorState(OperatorId operatorId,
                            UserId registeringUserId,
                            OperatorDetails details,
                            OperatorProvisioningDetails provisioningDetails,
                            OperatorStatus status,
                            Instant createdAt,
                            Instant updatedAt) {
}
