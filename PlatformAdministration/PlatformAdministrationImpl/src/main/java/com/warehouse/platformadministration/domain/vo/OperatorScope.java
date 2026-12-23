package com.warehouse.platformadministration.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record OperatorScope(TenantId operatorId, UserId actingUserId) {
}
