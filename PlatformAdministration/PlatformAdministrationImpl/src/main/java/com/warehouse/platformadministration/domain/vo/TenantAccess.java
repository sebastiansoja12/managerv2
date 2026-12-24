package com.warehouse.platformadministration.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;

public record TenantAccess(TenantId tenantId, long activeSessions) {
}
