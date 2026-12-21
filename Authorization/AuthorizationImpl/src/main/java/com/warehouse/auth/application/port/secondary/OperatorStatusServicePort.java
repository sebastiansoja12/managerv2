package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.OperatorId;

public interface OperatorStatusServicePort {

    boolean isActive(final OperatorId operatorId);
}
