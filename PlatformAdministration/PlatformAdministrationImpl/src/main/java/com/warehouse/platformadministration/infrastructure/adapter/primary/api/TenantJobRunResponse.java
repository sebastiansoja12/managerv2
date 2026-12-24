package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

public record TenantJobRunResponse(String jobType, boolean asynchronous, int affected, Integer total) {
}
