package com.warehouse.auth;

import com.warehouse.commonassets.identificator.TenantId;

public interface CurrentOperatorService {
    TenantId getCurrentOperatorId();
}
