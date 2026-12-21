package com.warehouse.process.application.port.secondary;

import com.warehouse.commonassets.identificator.OperatorId;

public interface OperatorContextPort {

    OperatorId getCurrentOperatorId();

    void runAs(final OperatorId operatorId, final Runnable operation);
}
