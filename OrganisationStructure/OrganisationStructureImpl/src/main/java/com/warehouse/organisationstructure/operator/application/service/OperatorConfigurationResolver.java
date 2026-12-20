package com.warehouse.organisationstructure.operator.application.service;

import com.warehouse.organisationstructure.operator.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

public class OperatorConfigurationResolver {

    private final OperatorConfigurationServicePort operatorConfigurationServicePort;

    public OperatorConfigurationResolver(final OperatorConfigurationServicePort operatorConfigurationServicePort) {
        this.operatorConfigurationServicePort = operatorConfigurationServicePort;
    }

    public OperatorConfiguration resolve(final OperatorSnapshot snapshot) {
        return operatorConfigurationServicePort.findByOperatorId(snapshot.operatorId())
                .orElseGet(() -> defaultFor(snapshot));
    }

    public OperatorConfiguration requestedOrDefault(final OperatorConfiguration requested,
                                                    final OperatorSnapshot snapshot) {
        return requested != null ? requested : defaultFor(snapshot);
    }

    public OperatorConfiguration defaultFor(final OperatorSnapshot snapshot) {
        return OperatorConfiguration.defaultFor(snapshot.supportsInternationalShipping(),
                snapshot.supportsCashOnDelivery(), snapshot.supportsLockers());
    }
}
