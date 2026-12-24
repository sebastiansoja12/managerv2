package com.warehouse.returning.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;

public record ReturnRequestTenant(TenantId tenantId, String name) {
}
