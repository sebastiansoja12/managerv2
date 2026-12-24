package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.command.EraseTenantDataCommand;
import com.warehouse.platformadministration.domain.model.TenantDataErasure;
import com.warehouse.platformadministration.domain.model.TenantDataExport;

import java.util.Optional;

public interface TenantDataPort {

    TenantDataExport export(final TenantId tenantId);

    TenantDataErasure erase(final TenantId tenantId, final EraseTenantDataCommand command);

    Optional<TenantDataErasure> findLastErasure(final TenantId tenantId);
}
