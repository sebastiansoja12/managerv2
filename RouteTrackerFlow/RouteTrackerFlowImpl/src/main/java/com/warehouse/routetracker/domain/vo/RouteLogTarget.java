package com.warehouse.routetracker.domain.vo;

import java.util.Objects;

import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.vo.identifier.PalletId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public record RouteLogTarget(RouteLogTargetType type, String id) {

    public RouteLogTarget {
        Objects.requireNonNull(type, "Route log target type is required");
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Route log target id cannot be blank");
        }
    }

    public static RouteLogTarget shipment(final ShipmentId shipmentId) {
        return new RouteLogTarget(RouteLogTargetType.SHIPMENT, shipmentId.value().toString());
    }

    public static RouteLogTarget pallet(final PalletId palletId) {
        return new RouteLogTarget(RouteLogTargetType.PALLET, palletId.value());
    }
}
