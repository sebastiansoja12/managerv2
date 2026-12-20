package com.warehouse.organisationstructure.operator.application.service;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorRepository;

public class OperatorIdAllocator {

    private static final long MIN_OPERATOR_ID = 10000L;
    private static final long MAX_OPERATOR_ID = 99999L;

    private final OperatorRepository operatorRepository;

    public OperatorIdAllocator(final OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    public synchronized OperatorId next() {
        long nextValue = operatorRepository.findMaxOperatorIdValue()
                .map(value -> Math.max(value + 1, MIN_OPERATOR_ID))
                .orElse(MIN_OPERATOR_ID);
        while (nextValue <= MAX_OPERATOR_ID) {
            final OperatorId operatorId = OperatorId.of(nextValue);
            if (!operatorRepository.existsById(operatorId)) {
                return operatorId;
            }
            nextValue++;
        }
        throw new IllegalStateException("No available 5 digit operator id");
    }
}
