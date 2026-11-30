package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ShipmentDto;

public class DeliverableShipment {
    private ShipmentId shipmentId;
    private String senderEmail;
    private String recipientEmail;
    private String shipmentStatus;
    private Boolean locked;

    public DeliverableShipment(final ShipmentId shipmentId,
                               final String senderEmail,
                               final String recipientEmail,
                               final String shipmentStatus,
                               final Boolean locked) {
        this.shipmentId = shipmentId;
        this.senderEmail = senderEmail;
        this.recipientEmail = recipientEmail;
        this.shipmentStatus = shipmentStatus;
        this.locked = locked;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getShipmentStatus() {
        return shipmentStatus;
    }

    public Boolean isLocked() {
        return locked;
    }

    public static DeliverableShipment from(final ShipmentDto shipment) {
        final ShipmentId id = new ShipmentId(shipment.shipmentId().getValue());
		return new DeliverableShipment(id, shipment.sender().getEmail(),
				shipment.recipient().getEmail(), shipment.shipmentStatus().name(), shipment.locked());
	}

    public static DeliverableShipmentBuilder builder() {
        return new DeliverableShipmentBuilder();
    }

    public static class DeliverableShipmentBuilder {

        private ShipmentId shipmentId;
        private String senderEmail;
        private String recipientEmail;
        private String shipmentStatus;
        private Boolean locked;

        DeliverableShipmentBuilder() {
        }

        public DeliverableShipmentBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliverableShipmentBuilder senderEmail(final String senderEmail) {
            this.senderEmail = senderEmail;
            return this;
        }

        public DeliverableShipmentBuilder recipientEmail(final String recipientEmail) {
            this.recipientEmail = recipientEmail;
            return this;
        }

        public DeliverableShipmentBuilder shipmentStatus(final String shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public DeliverableShipmentBuilder locked(final Boolean locked) {
            this.locked = locked;
            return this;
        }

        public DeliverableShipment build() {
            return new DeliverableShipment(shipmentId, senderEmail, recipientEmail, shipmentStatus, locked);
        }
    }
}
