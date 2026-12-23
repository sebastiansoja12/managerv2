package com.warehouse.auth.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record DecodedApiTenant(UserId userId, TenantId operatorId, String username) {
}
