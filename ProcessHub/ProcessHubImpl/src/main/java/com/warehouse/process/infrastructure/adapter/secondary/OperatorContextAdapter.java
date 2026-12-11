package com.warehouse.process.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.process.application.port.secondary.OperatorContextPort;

public class OperatorContextAdapter implements OperatorContextPort {

    private final OperatorContextProvider operatorContextProvider;
    private final OperatorContext operatorContext;

    public OperatorContextAdapter(final OperatorContextProvider operatorContextProvider,
                                  final OperatorContext operatorContext) {
        this.operatorContextProvider = operatorContextProvider;
        this.operatorContext = operatorContext;
    }

    @Override
    public OperatorId getCurrentOperatorId() {
        return this.operatorContextProvider.currentOperatorId();
    }

    @Override
    public void runAs(final OperatorId operatorId, final Runnable operation) {
        this.operatorContext.runAs(operatorId, operation);
    }
}
