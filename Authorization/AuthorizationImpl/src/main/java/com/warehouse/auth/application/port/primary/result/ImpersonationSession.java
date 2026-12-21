package com.warehouse.auth.application.port.primary.result;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public record ImpersonationSession(String accessToken, UserId userId, String username, OperatorId operatorId) {
}
