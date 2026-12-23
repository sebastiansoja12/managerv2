package com.warehouse.organisationstructure.subscription;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.secondary.CurrentOperatorServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.OperatorServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.OperatorSubscriptionRepository;
import com.warehouse.organisationstructure.subscription.application.port.secondary.PlatformActorServicePort;
import com.warehouse.organisationstructure.subscription.domain.model.OperatorSubscription;
import com.warehouse.organisationstructure.subscription.domain.vo.PlatformActor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class InMemoryOperatorSubscriptionStore implements OperatorSubscriptionRepository, OperatorServicePort,
        PlatformActorServicePort, CurrentOperatorServicePort {

    private final Map<TenantId, OperatorSubscription> subscriptions = new HashMap<>();

    private final Set<TenantId> existingOperators;

    private PlatformActor platformActor;

    private TenantId currentOperatorId;

    public InMemoryOperatorSubscriptionStore(final Set<TenantId> existingOperators) {
        this.existingOperators = existingOperators;
    }

    public void actAsPlatformActor(final PlatformActor actor) {
        this.platformActor = actor;
    }

    public void actAsOperator(final TenantId operatorId) {
        this.currentOperatorId = operatorId;
    }

    @Override
    public Optional<OperatorSubscription> find(final TenantId operatorId) {
        return Optional.ofNullable(subscriptions.get(operatorId));
    }

    @Override
    public OperatorSubscription save(final OperatorSubscription operatorSubscription) {
        subscriptions.put(operatorSubscription.getOperatorId(), operatorSubscription);
        return operatorSubscription;
    }

    @Override
    public boolean exists(final TenantId operatorId) {
        return existingOperators.contains(operatorId);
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
    public Optional<TenantId> currentOperatorId() {
        return Optional.ofNullable(currentOperatorId);
    }
}
