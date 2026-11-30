package com.warehouse.shipment.application.port.primary.command;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;

public record ShipmentStatusRequest(ShipmentId shipmentId, ShipmentStatus shipmentStatus) {
    public static ShipmentStatusRequestBuilder builder() {
        return new ShipmentStatusRequestBuilder();
    }

    public static class ShipmentStatusRequestBuilder {

        private ShipmentId shipmentId;
        private ShipmentStatus shipmentStatus;

        ShipmentStatusRequestBuilder() {
        }

        public ShipmentStatusRequestBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ShipmentStatusRequestBuilder shipmentStatus(final ShipmentStatus shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public ShipmentStatusRequest build() {
            return new ShipmentStatusRequest(shipmentId, shipmentStatus);
        }
    }
}
