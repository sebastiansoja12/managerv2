package com.warehouse.deliverymissed.domain.vo;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;

public class UpdateStatusShipmentRequest {
    private final ShipmentId shipmentId;
    private final ShipmentStatus shipmentStatus = ShipmentStatus.DELIVERY;

    UpdateStatusShipmentRequest(final ShipmentId shipmentId) {
        this.shipmentId = shipmentId;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public static UpdateStatusShipmentRequestBuilder builder() {
        return new UpdateStatusShipmentRequestBuilder();
    }

    public static class UpdateStatusShipmentRequestBuilder {

        private ShipmentId shipmentId;

        UpdateStatusShipmentRequestBuilder() {
        }

        public UpdateStatusShipmentRequestBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public UpdateStatusShipmentRequest build() {
            return new UpdateStatusShipmentRequest(shipmentId);
        }
    }
}
