package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.vo.TenantApiKey;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantUser;

import java.util.List;

public interface TenantUserServicePort {

    List<TenantUser> findAll(final TenantScope tenantScope);

    UserId create(final TenantScope tenantScope, final CreateTenantUserCommand command);

    List<TenantApiKey> findApiKeys(final TenantScope tenantScope);

    void revokeApiKey(final TenantScope tenantScope, final UserId userId);

    int anonymizeAll(final TenantScope tenantScope);
}
