package com.warehouse.organisationstructure.subscription.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.domain.model.TenantSubscription;

import java.util.Optional;

public interface TenantSubscriptionRepository {

    Optional<TenantSubscription> find(final TenantId tenantId);

    TenantSubscription save(final TenantSubscription tenantSubscription);
}
