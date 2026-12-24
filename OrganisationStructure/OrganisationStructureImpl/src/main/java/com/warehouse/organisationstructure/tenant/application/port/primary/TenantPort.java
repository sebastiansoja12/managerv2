package com.warehouse.organisationstructure.tenant.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;

import java.util.List;
import java.util.Set;

public interface TenantPort {
    List<TenantView> getAll();
    TenantView getById(final TenantId tenantId);
    boolean exists(final TenantId tenantId);
    boolean isActive(final TenantId tenantId);
    TenantId create(final CreateTenantCommand command);
    TenantView update(final TenantId tenantId, final UpdateTenantCommand command);

    void assignRegisteringUser(final TenantId tenantId, final UserId userId);
    Set<TenantId> findAllActive();
}
