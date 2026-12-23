package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.Optional;

public interface TenantServicePort {

    Optional<TenantScope> findScope(final TenantId tenantId);

    Optional<TenantProfile> findProfile(final TenantId tenantId);
}
