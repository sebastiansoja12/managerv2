package com.warehouse.message.api;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.message.domain.model.Message;

public enum ShipmentStatusDto {
    PLANNED,

    CREATED,

    PREPARED,

    COLLECTED,

    ACCEPTED,

    REROUTE,

    SENT,

    HANDOVER,

    DELIVERY,

    RETURN,

    REDIRECT, OUT_FOR_DELIVERY;

    public static ShipmentStatusDto from(final Message message) {
        final ShipmentStatus shipmentStatus = message.getShipmentStatus();
        return switch (shipmentStatus) {
            case PLANNED -> PLANNED;
            case CREATED -> CREATED;
            case PREPARED -> PREPARED;
            case COLLECTED -> COLLECTED;
            case ACCEPTED -> ACCEPTED;
            case REROUTE -> REROUTE;
            case SENT -> SENT;
            case OUT_FOR_DELIVERY -> OUT_FOR_DELIVERY;
            case HANDOVER -> HANDOVER;
            case DELIVERY -> DELIVERY;
            case RETURN -> RETURN;
            case REDIRECT -> REDIRECT;
            default -> null;
        };
    }
}
