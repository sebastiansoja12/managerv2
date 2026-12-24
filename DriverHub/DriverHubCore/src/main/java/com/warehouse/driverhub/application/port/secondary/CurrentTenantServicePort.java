package com.warehouse.driverhub.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface CurrentTenantServicePort {
    TenantId currentTenantId();
}
