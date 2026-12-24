package com.warehouse.organisationstructure.subscription.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignStarterSubscriptionCommand;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignSubscriptionCommand;
import com.warehouse.organisationstructure.subscription.application.port.primary.result.TenantSubscriptionResult;

import java.util.Optional;

public interface TenantSubscriptionPort {

    Optional<TenantSubscriptionResult> find(final TenantId tenantId);

    TenantSubscriptionResult assign(final AssignSubscriptionCommand command);

    Optional<TenantSubscriptionResult> findCurrent();

    boolean isCurrentAccessAllowed();

    void assignStarter(final AssignStarterSubscriptionCommand command);
}
