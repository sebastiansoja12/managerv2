package com.warehouse.chat.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record ChatPresence(String sessionId, UserId userId, TenantId operatorId) {
}
