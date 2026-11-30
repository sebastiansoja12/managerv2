package com.warehouse.pickuppoint.application.service;

import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.pickuppoint.application.port.primary.command.PickupPointConfigurationCommand;
import com.warehouse.pickuppoint.application.port.secondary.OperatorFeatureServicePort;
import com.warehouse.pickuppoint.application.port.secondary.PickupPointCoordinatesServicePort;
import com.warehouse.pickuppoint.domain.enumeration.PickupPointType;
import com.warehouse.pickuppoint.domain.exception.PickupPointTypeNotEnabledException;
import com.warehouse.pickuppoint.domain.model.PickupPoint;
import com.warehouse.pickuppoint.domain.vo.GeoCoordinates;
import com.warehouse.pickuppoint.domain.vo.PickupPointCode;

import java.time.Instant;
import java.util.Objects;

public class PickupPointConfigurationService {

    private final PickupPointCoordinatesServicePort pickupPointCoordinatesServicePort;

    private final OperatorFeatureServicePort operatorFeatureServicePort;

    public PickupPointConfigurationService(final PickupPointCoordinatesServicePort pickupPointCoordinatesServicePort,
                                           final OperatorFeatureServicePort operatorFeatureServicePort) {
        this.pickupPointCoordinatesServicePort = pickupPointCoordinatesServicePort;
        this.operatorFeatureServicePort = operatorFeatureServicePort;
    }

    public PickupPoint create(
            final PickupPointCode code,
            final PickupPointConfigurationCommand configuration,
            final Instant timestamp) {
        ensureTypeEnabled(configuration.type());
        return PickupPoint.create(
                PickupPointId.generate(),
                code,
                configuration.name(),
                configuration.type(),
                configuration.capabilities(),
                configuration.address(),
                this.pickupPointCoordinatesServicePort.getCoordinates(configuration.address()),
                configuration.departmentId(),
                configuration.contact(),
                configuration.accessInstructions(),
                configuration.openingSchedule(),
                configuration.servicePolicy(),
                configuration.externalReference(),
                timestamp);
    }

    public void configure(
            final PickupPoint pickupPoint,
            final PickupPointConfigurationCommand configuration,
            final Instant timestamp) {
        ensureTypeEnabled(configuration.type());
        pickupPoint.changeType(configuration.type(), timestamp);
        pickupPoint.changeCapabilities(configuration.capabilities(), timestamp);
        pickupPoint.updateDetails(
                configuration.name(),
                configuration.address(),
                coordinates(pickupPoint, configuration),
                configuration.departmentId(),
                configuration.contact(),
                configuration.accessInstructions(),
                configuration.externalReference(),
                timestamp);
        pickupPoint.changeOpeningSchedule(configuration.openingSchedule(), timestamp);
        pickupPoint.changeServicePolicy(configuration.servicePolicy(), timestamp);
    }

    private void ensureTypeEnabled(final PickupPointType type) {
        if (type != null && !this.operatorFeatureServicePort.currentFeatures().contains(type.requiredFeature())) {
            throw new PickupPointTypeNotEnabledException(type, type.requiredFeature());
        }
    }

    private GeoCoordinates coordinates(
            final PickupPoint pickupPoint,
            final PickupPointConfigurationCommand configuration) {
        if (Objects.equals(pickupPoint.snapshot().address(), configuration.address())) {
            return pickupPoint.snapshot().coordinates();
        }
        return this.pickupPointCoordinatesServicePort.getCoordinates(configuration.address());
    }
}
