package com.warehouse.organisationstructure.tenant.application.port.secondary;

import java.util.function.Consumer;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

public interface TenantUserNotifyPort {
    UserId notifyTenantCreated(final TenantSnapshot snapshot, final Consumer<UserId> beforeUserCreated);
}
