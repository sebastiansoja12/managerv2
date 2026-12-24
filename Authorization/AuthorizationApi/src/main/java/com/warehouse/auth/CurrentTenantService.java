package com.warehouse.auth;

import com.warehouse.commonassets.identificator.TenantId;

public interface CurrentTenantService {
    TenantId getCurrentTenantId();
}
