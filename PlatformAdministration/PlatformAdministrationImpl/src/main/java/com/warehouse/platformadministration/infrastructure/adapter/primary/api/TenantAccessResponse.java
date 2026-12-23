package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

public record TenantAccessResponse(Long tenantId, long activeSessions) {
}
