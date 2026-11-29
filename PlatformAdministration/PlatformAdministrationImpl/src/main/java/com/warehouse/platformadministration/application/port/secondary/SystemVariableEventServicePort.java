package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.model.SystemVariable;

public interface SystemVariableEventServicePort {

    /** Must run inside the transaction that stores the variable (transactional outbox). */
    void publishChanged(final SystemVariable systemVariable);
}
