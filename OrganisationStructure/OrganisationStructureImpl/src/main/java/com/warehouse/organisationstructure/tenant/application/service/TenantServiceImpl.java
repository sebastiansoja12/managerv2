package com.warehouse.organisationstructure.tenant.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenant.application.service.TenantConfigurationResolver;
import com.warehouse.organisationstructure.tenant.domain.event.TenantChangedEvent;
import com.warehouse.organisationstructure.tenant.domain.event.TenantCreatedEvent;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;
    private final TenantConfigurationServicePort tenantConfigurationServicePort;
    private final TenantConfigurationResolver tenantConfigurationResolver;
    private final DomainEventPublisher domainEventPublisher;
    private final Clock clock;

    public TenantServiceImpl(final TenantRepository tenantRepository,
                               final TenantConfigurationServicePort tenantConfigurationServicePort,
                               final TenantConfigurationResolver tenantConfigurationResolver,
                               final DomainEventPublisher domainEventPublisher,
                               final Clock clock) {
        this.tenantRepository = tenantRepository;
        this.tenantConfigurationServicePort = tenantConfigurationServicePort;
        this.tenantConfigurationResolver = tenantConfigurationResolver;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    @Override
    public List<TenantView> getAll() {
        return tenantRepository.findAll()
                .stream()
                .map(Tenant::snapshot)
                .map(snapshot -> new TenantView(snapshot, tenantConfigurationResolver.resolve(snapshot)))
                .toList();
    }

    @Override
    public TenantView getById(final TenantId tenantId) {
        final Tenant tenant = load(tenantId);
        return new TenantView(tenant.snapshot(), tenantConfigurationResolver.resolve(tenant.snapshot()));
    }

    @Override
    public boolean exists(final TenantId tenantId) {
        return tenantRepository.existsById(tenantId);
    }

    @Override
    public boolean isActive(final TenantId tenantId) {
        return tenantRepository.findById(tenantId)
                .map(Tenant::isActive)
                .orElse(false);
    }

    @Override
    @Transactional
    public void create(final Tenant tenant, final TenantConfiguration configuration) {
        this.tenantRepository.save(tenant);
        this.tenantConfigurationServicePort.save(tenant.getTenantId(),
                tenantConfigurationResolver.requestedOrDefault(configuration, tenant.snapshot()));
        this.domainEventPublisher.publish(new TenantCreatedEvent(tenant.snapshot(), clock.instant()));
    }

    @Override
    @Transactional
    public TenantView update(final TenantId tenantId, final UpdateTenantCommand command) {
        final Tenant tenant = load(tenantId);
        tenant.update(command.details(), command.status(), clock.instant());
        this.tenantRepository.save(tenant);
        this.tenantConfigurationServicePort.save(tenantId, command.configuration());
        this.domainEventPublisher.publish(new TenantChangedEvent(tenant.snapshot(), clock.instant()));
        return getById(tenantId);
    }

    @Override
    public void assignRegisteringUser(final TenantId tenantId, final UserId userId) {
        final Tenant tenant = load(tenantId);
        tenant.assignRegisteringUser(userId, clock.instant());
        this.tenantRepository.save(tenant);
    }

    private Tenant load(final TenantId tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
    }
}
