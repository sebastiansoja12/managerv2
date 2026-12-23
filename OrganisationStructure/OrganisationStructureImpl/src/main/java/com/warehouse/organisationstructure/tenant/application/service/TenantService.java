package com.warehouse.organisationstructure.tenant.application.service;

import java.util.List;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public interface TenantService {

    List<TenantView> getAll();

    TenantView getById(final TenantId tenantId);

    boolean exists(final TenantId tenantId);

    boolean isActive(final TenantId tenantId);

    void create(final Tenant tenant, final TenantConfiguration configuration);

    TenantView update(final TenantId tenantId, final UpdateTenantCommand command);

    void assignRegisteringUser(final TenantId tenantId, final UserId userId);
}
