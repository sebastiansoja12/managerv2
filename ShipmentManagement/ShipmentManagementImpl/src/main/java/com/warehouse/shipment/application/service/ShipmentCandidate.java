package com.warehouse.shipment.application.service;

import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentServiceProfile;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentMetrics;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;

public record ShipmentCandidate(ShipmentCreateCommand command,
                                OperatorShipmentConfiguration configuration,
                                Party sender,
                                Party recipient) {

    public ShipmentServiceLevel serviceLevel() {
        return this.command.getServiceLevel() == null
                ? this.configuration.workflowSettings().defaultServiceLevel()
                : this.command.getServiceLevel();
    }

    public ShipmentServiceProfile serviceProfile() {
        return new ShipmentServiceProfile(this.sender.getCountryCode(), this.recipient.getCountryCode(),
                serviceLevel(), this.command.getShipmentPriority(), this.command.getPickupMethod(),
                this.command.getDeliveryMethod(), this.command.getDeclaredValue());
    }

    public ShipmentMetrics metrics() {
        return ShipmentMetrics.from(this.command.getDimensions(), this.command.getWeight(),
                this.command.getDeclaredValue());
    }
}
