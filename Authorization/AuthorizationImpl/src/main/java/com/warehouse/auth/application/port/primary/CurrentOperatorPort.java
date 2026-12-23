package com.warehouse.auth.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;

public interface CurrentOperatorPort {
    TenantId getCurrentOperatorId();
}
