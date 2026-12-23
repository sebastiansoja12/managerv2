package com.warehouse.organisationstructure.tenant.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.domain.model.TenantFactory;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.service.TenantCommandValidator;
import com.warehouse.organisationstructure.tenant.application.service.TenantIdAllocator;
import com.warehouse.organisationstructure.tenant.application.service.TenantProvisioningDetailsAssembler;
import com.warehouse.organisationstructure.tenant.application.service.TenantService;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TenantPortImpl implements TenantPort {

    private final TenantService tenantService;
    private final TenantFactory tenantFactory;
    private final TenantCommandValidator tenantCommandValidator;
    private final TenantProvisioningDetailsAssembler tenantProvisioningDetailsAssembler;
    private final TenantIdAllocator tenantIdAllocator;

    public TenantPortImpl(final TenantService tenantService,
                            final TenantFactory tenantFactory,
                            final TenantCommandValidator tenantCommandValidator,
                            final TenantProvisioningDetailsAssembler tenantProvisioningDetailsAssembler,
                            final TenantIdAllocator tenantIdAllocator) {
        this.tenantService = tenantService;
        this.tenantFactory = tenantFactory;
        this.tenantCommandValidator = tenantCommandValidator;
        this.tenantProvisioningDetailsAssembler = tenantProvisioningDetailsAssembler;
        this.tenantIdAllocator = tenantIdAllocator;
    }

    @Override
    public List<TenantView> getAll() {
        return tenantService.getAll();
    }

    @Override
    public TenantView getById(final TenantId tenantId) {
        return tenantService.getById(tenantId);
    }

    @Override
    public boolean exists(final TenantId tenantId) {
        return tenantService.exists(tenantId);
    }

    @Override
    public boolean isActive(final TenantId tenantId) {
        return tenantService.isActive(tenantId);
    }

    @Override
    public TenantId create(final CreateTenantCommand command) {
        tenantCommandValidator.validate(command);
        final TenantId tenantId = tenantIdAllocator.next();
        final TenantProvisioningDetails provisioningDetails = tenantProvisioningDetailsAssembler.assemble(command);
        final Tenant tenant = tenantFactory.create(tenantId, command.details(), provisioningDetails);
        tenantService.create(tenant, command.configuration());
        return tenantId;
    }

    @Override
    public TenantView update(final TenantId tenantId, final UpdateTenantCommand command) {
        tenantCommandValidator.validate(command);
        return tenantService.update(tenantId, command);
    }

    @Override
    public Set<TenantId> findAllActive() {
        return tenantService.getAll().stream()
                .map(view -> view.tenant().tenantId())
                .collect(Collectors.toSet());
    }

    @Override
    public void assignRegisteringUser(final TenantId tenantId, final UserId userId) {
        tenantService.assignRegisteringUser(tenantId, userId);
    }
}
