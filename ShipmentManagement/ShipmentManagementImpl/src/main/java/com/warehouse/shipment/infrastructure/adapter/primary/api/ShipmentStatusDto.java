package com.warehouse.shipment.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.ShipmentStatus;

public enum ShipmentStatusDto {
    PLANNED,

    CREATED,

    PREPARED,

    COLLECTED,

    ACCEPTED,

    REROUTE,

    SENT,

    HANDOVER,

    UNDELIVERABLE,

    LOST,

    DELIVERY,

    RETURN,

    REDIRECT,

    CANCELED,
    OUT_FOR_DELIVERY;

    public static ShipmentStatusDto from(final ShipmentStatus shipmentStatus) {
        return ShipmentStatusDto.valueOf(shipmentStatus.name());
    }
}
