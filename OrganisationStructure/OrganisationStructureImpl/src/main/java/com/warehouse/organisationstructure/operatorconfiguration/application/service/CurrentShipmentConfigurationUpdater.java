package com.warehouse.organisationstructure.operatorconfiguration.application.service;

import java.util.Optional;
import java.util.function.UnaryOperator;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentConfiguration;

public class CurrentShipmentConfigurationUpdater {

    private final OperatorConfigurationService operatorConfigurationService;
    private final CurrentOperatorService currentOperatorService;

    public CurrentShipmentConfigurationUpdater(final OperatorConfigurationService operatorConfigurationService,
                                               final CurrentOperatorService currentOperatorService) {
        this.operatorConfigurationService = operatorConfigurationService;
        this.currentOperatorService = currentOperatorService;
    }

    public OperatorConfiguration update(final UnaryOperator<ShipmentConfiguration> shipmentConfigurationChange) {
        final OperatorId operatorId = currentOperatorService.getCurrentOperatorId();
        final OperatorConfiguration currentConfiguration = operatorConfigurationService.getByOperatorId(operatorId)
                .orElseGet(() -> OperatorConfiguration.defaultFor(false, false, false));
        final ShipmentConfiguration currentShipmentConfiguration = Optional
                .ofNullable(currentConfiguration.getShipmentConfiguration())
                .orElseGet(ShipmentConfiguration::defaultConfiguration);
        return operatorConfigurationService.create(operatorId, currentConfiguration.withShipmentConfiguration(
                shipmentConfigurationChange.apply(currentShipmentConfiguration)));
    }
}
