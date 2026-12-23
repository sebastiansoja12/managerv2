package com.warehouse.organisationstructure.subscription.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.util.Optional;

public interface CurrentOperatorServicePort {

    Optional<TenantId> currentOperatorId();
}
