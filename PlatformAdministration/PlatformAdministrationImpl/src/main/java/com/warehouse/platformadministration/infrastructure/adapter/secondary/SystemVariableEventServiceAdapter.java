package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.eventoutbox.system.SystemVariableChangedIntegrationEvent;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableEventServicePort;
import com.warehouse.platformadministration.domain.model.SystemVariable;

public class SystemVariableEventServiceAdapter implements SystemVariableEventServicePort {

    private final IntegrationEventPublisher integrationEventPublisher;

    public SystemVariableEventServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void publishChanged(final SystemVariable systemVariable) {
        integrationEventPublisher.publish(
                new SystemVariableChangedIntegrationEvent(systemVariable.key(), systemVariable.value()));
    }
}
