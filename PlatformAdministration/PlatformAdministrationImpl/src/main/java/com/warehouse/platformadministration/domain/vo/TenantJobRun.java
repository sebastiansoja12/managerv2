package com.warehouse.platformadministration.domain.vo;

import com.warehouse.platformadministration.domain.enumeration.TenantJobType;

public record TenantJobRun(TenantJobType jobType, boolean asynchronous, int affected, Integer total) {
}
