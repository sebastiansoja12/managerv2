package com.warehouse.organisationstructure.subscription;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.secondary.CurrentTenantServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantSubscriptionRepository;
import com.warehouse.organisationstructure.subscription.application.port.secondary.PlatformActorServicePort;
import com.warehouse.organisationstructure.subscription.domain.model.TenantSubscription;
import com.warehouse.organisationstructure.subscription.domain.vo.PlatformActor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class InMemoryTenantSubscriptionStore implements TenantSubscriptionRepository, TenantServicePort,
        PlatformActorServicePort, CurrentTenantServicePort {

    private final Map<TenantId, TenantSubscription> subscriptions = new HashMap<>();

    private final Set<TenantId> existingTenants;

    private PlatformActor platformActor;

    private TenantId currentTenantId;

    public InMemoryTenantSubscriptionStore(final Set<TenantId> existingTenants) {
        this.existingTenants = existingTenants;
    }

    public void actAsPlatformActor(final PlatformActor actor) {
        this.platformActor = actor;
    }

    public void actAsTenant(final TenantId tenantId) {
        this.currentTenantId = tenantId;
    }

    @Override
    public Optional<TenantSubscription> find(final TenantId tenantId) {
        return Optional.ofNullable(subscriptions.get(tenantId));
    }

    @Override
    public TenantSubscription save(final TenantSubscription tenantSubscription) {
        subscriptions.put(tenantSubscription.getTenantId(), tenantSubscription);
        return tenantSubscription;
    }

    @Override
    public boolean exists(final TenantId tenantId) {
        return existingTenants.contains(tenantId);
    }

    @Override
    public Optional<PlatformActor> currentActor() {
        return Optional.ofNullable(platformActor);
    }

    @Override
    public boolean isPlatformActorRequest() {
        return platformActor != null;
    }

    @Override
    public Optional<TenantId> currentTenantId() {
        return Optional.ofNullable(currentTenantId);
    }
}
