package com.warehouse.departmentmap.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public interface CurrentUserServicePort {
    TenantId currentTenantId();
    UserId currentUserId();
}
