package com.warehouse.deliveryhandover.application.port.primary;

import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;

public class HandoverRequirementsPortImpl implements HandoverRequirementsPort {

    private final OperatorConfigurationServicePort operatorConfigurationServicePort;

    public HandoverRequirementsPortImpl(final OperatorConfigurationServicePort operatorConfigurationServicePort) {
        this.operatorConfigurationServicePort = operatorConfigurationServicePort;
    }

    @Override
    public boolean isHandoverTokenRequired() {
        return operatorConfigurationServicePort.isHandoverTokenRequired();
    }
}
