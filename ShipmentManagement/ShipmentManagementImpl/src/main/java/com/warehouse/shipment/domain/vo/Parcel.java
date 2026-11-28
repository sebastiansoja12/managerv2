package com.warehouse.shipment.domain.vo;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.ShipmentId;

public class Parcel {
    
    private final Party sender;

    private final Party recipient;

    private final ShipmentStatus shipmentStatus;

    private final ShipmentType shipmentType;

    private final ShipmentId shipmentRelatedId;

    private final double price;

    private final LocalDateTime createdAt;

    private final LocalDateTime updatedAt;

    private final Boolean locked;

	public Parcel(final Party sender,
                  final Party recipient,
                  final ShipmentStatus shipmentStatus,
                  final ShipmentType shipmentType,
                  final ShipmentId shipmentRelatedId,
                  final double price,
                  final LocalDateTime createdAt,
                  final LocalDateTime updatedAt,
                  final Boolean locked) {
		this.sender = sender;
		this.recipient = recipient;
		this.shipmentStatus = shipmentStatus;
		this.shipmentType = shipmentType;
		this.shipmentRelatedId = shipmentRelatedId;
		this.price = price;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.locked = locked;
	}
    
    public Party getSender() {
        return sender;
    }

    public Party getRecipient() {
        return recipient;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public ShipmentType getShipmentType() {
        return shipmentType;
    }

    public ShipmentId getShipmentRelatedId() {
        return shipmentRelatedId;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Boolean getLocked() {
        return locked;
    }

    public static ParcelBuilder builder() {
        return new ParcelBuilder();
    }

    public static class ParcelBuilder {

        private Party sender;
        private Party recipient;
        private ShipmentStatus shipmentStatus;
        private ShipmentType shipmentType;
        private ShipmentId shipmentRelatedId;
        private double price;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Boolean locked;

        ParcelBuilder() {
        }

        public ParcelBuilder sender(final Party sender) {
            this.sender = sender;
            return this;
        }

        public ParcelBuilder recipient(final Party recipient) {
            this.recipient = recipient;
            return this;
        }

        public ParcelBuilder shipmentStatus(final ShipmentStatus shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public ParcelBuilder shipmentType(final ShipmentType shipmentType) {
            this.shipmentType = shipmentType;
            return this;
        }

        public ParcelBuilder shipmentRelatedId(final ShipmentId shipmentRelatedId) {
            this.shipmentRelatedId = shipmentRelatedId;
            return this;
        }

        public ParcelBuilder price(final double price) {
            this.price = price;
            return this;
        }

        public ParcelBuilder createdAt(final LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public ParcelBuilder updatedAt(final LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public ParcelBuilder locked(final Boolean locked) {
            this.locked = locked;
            return this;
        }

        public Parcel build() {
            return new Parcel(sender, recipient, shipmentStatus, shipmentType, shipmentRelatedId, price, createdAt, updatedAt, locked);
        }
    }
}
