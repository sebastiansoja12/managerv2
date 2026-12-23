package com.warehouse.organisationstructure.subscription.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.domain.model.OperatorSubscription;

import java.util.Optional;

public interface OperatorSubscriptionRepository {

    Optional<OperatorSubscription> find(final TenantId operatorId);

    OperatorSubscription save(final OperatorSubscription operatorSubscription);
}
