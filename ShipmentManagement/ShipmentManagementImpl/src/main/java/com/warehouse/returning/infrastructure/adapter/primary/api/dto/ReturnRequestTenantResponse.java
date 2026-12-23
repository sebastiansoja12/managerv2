package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.commonassets.identificator.TenantId;

public record ReturnRequestTenantResponse(TenantId tenantId, String name) {
}
