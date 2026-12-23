package com.warehouse.platformadministration.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;

public record OperatorAccess(TenantId operatorId, long activeSessions) {
}
