package com.warehouse.deliveryhandover.application.port.primary;

import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;

public class HandoverRequirementsPortImpl implements HandoverRequirementsPort {

    private final OperatorConfigurationServicePort operatorConfigurationServicePort;

    public HandoverRequirementsPortImpl(final OperatorConfigurationServicePort operatorConfigurationServicePort) {
        this.operatorConfigurationServicePort = operatorConfigurationServicePort;
    }

    @Override
    public ReceiverPolicy getReceiverPolicy() {
        return operatorConfigurationServicePort.getReceiverPolicy();
    }
}
