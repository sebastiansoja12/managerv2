package com.warehouse.auth.application.port.primary.result;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record ImpersonationSession(String accessToken, UserId userId, String username, TenantId operatorId) {
}
