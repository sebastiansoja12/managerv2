package com.warehouse.deliveryhandover.application.port.primary;

import com.warehouse.deliveryhandover.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;

public class HandoverRequirementsPortImpl implements HandoverRequirementsPort {

    private final TenantConfigurationServicePort tenantConfigurationServicePort;

    public HandoverRequirementsPortImpl(final TenantConfigurationServicePort tenantConfigurationServicePort) {
        this.tenantConfigurationServicePort = tenantConfigurationServicePort;
    }

    @Override
    public ReceiverPolicy getReceiverPolicy() {
        return tenantConfigurationServicePort.getReceiverPolicy();
    }
}
