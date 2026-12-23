package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public interface SecurityContextServicePort {

    UserId currentUserId();

    TenantId currentOperatorId();

    void clear();
}
