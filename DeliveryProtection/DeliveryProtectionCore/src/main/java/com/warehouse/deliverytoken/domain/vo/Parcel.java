package com.warehouse.deliverytoken.domain.vo;

import java.util.Objects;

import com.warehouse.commonassets.enumeration.ShipmentType;

public final class Parcel {
    private final Long id;

    private final Long parcelRelatedId;

    private final ShipmentType shipmentType;

    private final String destination;

    public Parcel(final Long id,
                  final Long parcelRelatedId,
                  final ShipmentType shipmentType,
                  final String destination) {
        this.id = id;
        this.parcelRelatedId = parcelRelatedId;
        this.shipmentType = shipmentType;
        this.destination = destination;
    }

    public Long getId() {
        return id;
    }

    public Long getParcelRelatedId() {
        return parcelRelatedId;
    }

    public ShipmentType getShipmentType() {
        return shipmentType;
    }

    public String getDestination() {
        return destination;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Parcel other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(parcelRelatedId, other.parcelRelatedId)
                && Objects.equals(shipmentType, other.shipmentType)
                && Objects.equals(destination, other.destination);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, parcelRelatedId, shipmentType, destination);
    }

    @Override
    public String toString() {
        return "Parcel(id=" + id
                + ", parcelRelatedId=" + parcelRelatedId
                + ", shipmentType=" + shipmentType
                + ", destination=" + destination + ")";
    }
}
